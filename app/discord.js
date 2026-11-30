// Discord Rich Presence for Mini Client: shows "Mini Client" on people's Discord profiles.
// Talks to the Discord app over its local pipe (\\?\pipe\discord-ipc-N) - no extra packages needed.
const net = require('net');

const CLIENT_ID = '1577095321534861313';
const RAW = 'https://raw.githubusercontent.com/xomaim/miniclient/main/';
const IMG = { normal: RAW + 'mod/src/main/resources/assets/miniclient/logo.png', xmas: RAW + 'app/ui/logo_xmas.png' };
const DOWNLOAD = 'https://github.com/xomaim/miniclient/releases/download/app-latest/MiniClient-Setup.exe';

let sock = null, ready = false, enabled = true, want = null, retry = null, nonce = 0, buf = Buffer.alloc(0);

function frame(op, obj) {
  const body = Buffer.from(JSON.stringify(obj), 'utf8');
  const h = Buffer.alloc(8);
  h.writeInt32LE(op, 0); h.writeInt32LE(body.length, 4);
  return Buffer.concat([h, body]);
}
function pipePath(i) { return process.platform === 'win32' ? '\\\\?\\pipe\\discord-ipc-' + i : (process.env.XDG_RUNTIME_DIR || process.env.TMPDIR || '/tmp') + '/discord-ipc-' + i; }

function connect(i = 0) {
  if (!enabled || sock || i > 9) { if (i > 9) later(); return; }
  const s = net.createConnection(pipePath(i));
  s.once('error', () => { s.destroy(); if (!sock) connect(i + 1); });
  s.once('connect', () => {
    sock = s;
    s.removeAllListeners('error');
    s.on('error', () => {});
    s.on('close', () => { sock = null; ready = false; later(); });
    s.on('data', onData);
    s.write(frame(0, { v: 1, client_id: CLIENT_ID }));     // handshake
  });
}
function later() { clearTimeout(retry); if (enabled) retry = setTimeout(() => connect(0), 15000); }

function onData(d) {
  buf = Buffer.concat([buf, d]);
  while (buf.length >= 8) {
    const op = buf.readInt32LE(0), len = buf.readInt32LE(4);
    if (buf.length < 8 + len) break;
    let msg = {};
    try { msg = JSON.parse(buf.slice(8, 8 + len).toString('utf8')); } catch (e) {}
    buf = buf.slice(8 + len);
    if (op === 1 && msg.evt === 'READY') { ready = true; push(); }
    if (op === 2) { try { sock.destroy(); } catch (e) {} }      // Discord closed the connection
  }
}

function push() {
  if (!sock || !ready) return;
  sock.write(frame(1, { cmd: 'SET_ACTIVITY', args: { pid: process.pid, activity: want }, nonce: String(++nonce) }));
}

// state: { playing, version, server, since, xmas, phone }
function update(state) {
  const st = state || {};
  const xmas = !!st.xmas;
  const activity = {
    details: st.playing ? 'Playing Minecraft ' + (st.version || '') : 'In the launcher',
    state: st.playing ? (st.phone ? 'Playing from their phone' : st.server ? 'On ' + st.server : 'With Mini Client') : (xmas ? 'Merry Christmas!' : 'Black and white Minecraft client'),
    assets: {
      large_image: xmas ? IMG.xmas : IMG.normal,
      large_text: xmas ? 'Mini Client - Merry Christmas!' : 'Mini Client',
    },
    buttons: [{ label: 'Get Mini Client', url: DOWNLOAD }],
    instance: false,
  };
  if (st.playing && st.since) activity.timestamps = { start: Math.floor(st.since / 1000) };
  want = activity;
  if (!enabled) return;
  if (sock && ready) push(); else if (!sock) connect(0);
}

function setEnabled(on) {
  enabled = !!on;
  if (!enabled) {
    clearTimeout(retry);
    if (sock && ready) { try { sock.write(frame(1, { cmd: 'SET_ACTIVITY', args: { pid: process.pid }, nonce: String(++nonce) })); } catch (e) {} }
    if (sock) { const s = sock; setTimeout(() => { try { s.destroy(); } catch (e) {} }, 300); }
    sock = null; ready = false;
  } else if (want) update(Object.assign({}, lastState));
}
let lastState = {};
function set(state) { lastState = state; update(state); }

module.exports = { set, setEnabled };
