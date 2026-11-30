// @ts-nocheck
// Ngoni — programu nzima kwenye faili moja (App.tsx).
// Inahitaji React 18+ pekee. Hakuna maktaba nyingine.
import React, { createContext, useCallback, useContext, useEffect, useLayoutEffect, useMemo, useRef, useState, useSyncExternalStore } from 'react';

const CSS = `
:root {
  --bg: #0b0710;
  --surface: #171021;
  --surface2: #241a35;
  --line: rgba(255, 255, 255, 0.09);
  --text: #fff8ec;
  --muted: #a99dba;
  --gold: #ffc145;
  --orange: #ff6b3d;
  --green: #10c98f;
  --red: #ff4d6d;
  --grad: linear-gradient(135deg, #ffc145, #ff6b3d);
  --nav-h: 64px;
  --inset: 0px;
}

* {
  box-sizing: border-box;
  margin: 0;
  padding: 0;
  -webkit-tap-highlight-color: transparent;
}
html,
body,
#root {
  height: 100%;
}
body {
  background: #000;
  color: var(--text);
  font-family: Inter, system-ui, -apple-system, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  overflow: hidden;
  -webkit-font-smoothing: antialiased;
}
button {
  font: inherit;
  color: inherit;
  background: none;
  border: 0;
  cursor: pointer;
}
button:disabled {
  cursor: not-allowed;
  opacity: 0.5;
}
input,
textarea {
  font: inherit;
  color: inherit;
}
:focus-visible {
  outline: 2px solid var(--gold);
  outline-offset: 2px;
}

.app {
  position: relative;
  height: 100vh;
  height: 100dvh;
  max-width: 480px;
  margin: 0 auto;
  background: var(--bg);
  overflow: hidden;
}

/* ---------- Skrini ---------- */
.screen {
  position: absolute;
  inset: 0 0 var(--nav-h) 0;
  overflow-y: auto;
}
.screen.full {
  inset: 0;
  overflow: hidden;
}
.overlay {
  position: absolute;
  inset: 0;
  z-index: 30;
  background: var(--bg);
  overflow-y: auto;
}
.overlay.viewer {
  z-index: 35;
  background: #000;
  overflow: hidden;
}
.page {
  position: relative;
  padding: 16px 16px 24px;
  min-height: 100%;
}
.page-title {
  font-size: 22px;
  margin-bottom: 16px;
}
.section {
  font-size: 15px;
  margin: 22px 0 10px;
  color: var(--gold);
  letter-spacing: 0.02em;
}
.muted {
  color: var(--muted);
}
.small {
  font-size: 13px;
}
.center {
  text-align: center;
}
.right {
  text-align: right;
}
.pad {
  padding: 24px 16px;
}

/* ---------- Vifaa vya msingi ---------- */
.avatar {
  border-radius: 50%;
  display: grid;
  place-items: center;
  color: #1a1020;
  font-weight: 800;
  border: 2px solid rgba(255, 255, 255, 0.85);
  flex-shrink: 0;
}
.logo {
  border-radius: 24%;
  background: var(--grad);
  color: #1a1020;
  font-weight: 900;
  display: grid;
  place-items: center;
  box-shadow: 0 10px 40px rgba(255, 107, 61, 0.35);
}
.btn {
  padding: 12px 20px;
  border-radius: 12px;
  font-weight: 700;
  transition: transform 0.1s, opacity 0.2s;
}
.btn:active:not(:disabled) {
  transform: scale(0.97);
}
.btn.primary {
  background: var(--grad);
  color: #1a1020;
}
.btn.ghost {
  background: var(--surface2);
  color: var(--text);
}
.btn.big {
  width: 100%;
  padding: 15px;
  font-size: 16px;
  border-radius: 14px;
}
.btn.small {
  padding: 8px 14px;
  font-size: 13px;
}
.icon-btn {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  font-size: 22px;
}
.input {
  width: 100%;
  background: var(--surface);
  border: 1px solid var(--line);
  border-radius: 12px;
  padding: 13px 14px;
  outline: none;
  resize: none;
}
.input:focus {
  border-color: var(--gold);
}
.input.otp {
  text-align: center;
  font-size: 28px;
  letter-spacing: 0.5em;
  padding-left: calc(14px + 0.5em);
}
label {
  display: block;
  font-size: 13px;
  color: var(--muted);
  margin: 14px 0 6px;
}
.error {
  color: var(--red);
  font-size: 14px;
  margin: 10px 0;
}
.row {
  display: flex;
  gap: 10px;
  margin-top: 16px;
}
.row .btn {
  flex: 1;
}
.center-row {
  justify-content: center;
}
.center-row .btn {
  flex: 0 1 auto;
  min-width: 130px;
}

/* ---------- Usajili ---------- */
.auth {
  position: absolute;
  inset: 0;
  overflow-y: auto;
  display: grid;
  place-items: center;
  padding: 24px;
  background: radial-gradient(circle at 20% 10%, rgba(255, 193, 69, 0.18), transparent 45%),
    radial-gradient(circle at 90% 90%, rgba(16, 201, 143, 0.16), transparent 45%), var(--bg);
}
.auth-inner {
  width: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}
.wordmark {
  font-size: 40px;
  font-weight: 900;
  margin-top: 14px;
  letter-spacing: -0.02em;
}
.kente {
  width: 120px;
  height: 6px;
  border-radius: 3px;
  margin: 10px 0 18px;
  background: repeating-linear-gradient(90deg, var(--gold) 0 14px, var(--red) 14px 28px, var(--green) 28px 42px, #1a1020 42px 46px);
}
.tagline {
  color: var(--muted);
  margin-bottom: 28px;
  max-width: 300px;
  line-height: 1.5;
}
.fine {
  color: var(--muted);
  font-size: 12px;
  margin-top: 16px;
  max-width: 300px;
}
.form {
  width: 100%;
  text-align: left;
}
.form h2 {
  font-size: 20px;
  margin-bottom: 6px;
}
.form .btn {
  margin-top: 12px;
}
.form .btn.ghost {
  width: 100%;
}
.demo {
  background: rgba(255, 193, 69, 0.12);
  border: 1px dashed var(--gold);
  color: var(--gold);
  padding: 10px 12px;
  border-radius: 10px;
  margin: 12px 0;
  font-size: 14px;
}
.demo strong {
  letter-spacing: 0.15em;
}

/* ---------- Feed ---------- */
.feed {
  position: absolute;
  inset: 0;
  overflow-y: scroll;
  scroll-snap-type: y mandatory;
  overscroll-behavior: contain;
  scrollbar-width: none;
  background: #000;
}
.feed::-webkit-scrollbar {
  display: none;
}
.feed-tabs {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  z-index: 6;
  display: flex;
  justify-content: center;
  gap: 22px;
  padding: calc(env(safe-area-inset-top, 0px) + 14px) 0 18px;
  background: linear-gradient(rgba(0, 0, 0, 0.55), transparent);
  pointer-events: none;
}
.feed-tabs button {
  pointer-events: auto;
  font-weight: 700;
  font-size: 16px;
  color: rgba(255, 255, 255, 0.65);
  padding-bottom: 4px;
  border-bottom: 3px solid transparent;
  text-shadow: 0 1px 6px rgba(0, 0, 0, 0.6);
}
.feed-tabs button.on {
  color: #fff;
  border-bottom-color: var(--gold);
}
.card {
  position: relative;
  height: 100%;
  scroll-snap-align: start;
  scroll-snap-stop: always;
  background: #000;
  overflow: hidden;
}
.card video {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}
.card::after {
  content: '';
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  height: 45%;
  background: linear-gradient(transparent, rgba(0, 0, 0, 0.7));
  pointer-events: none;
}
.video-missing {
  height: 100%;
  display: grid;
  place-content: center;
  justify-items: center;
  gap: 10px;
  color: var(--muted);
}
.tap {
  position: absolute;
  inset: 0;
  z-index: 1;
}
.pause-icon {
  position: absolute;
  inset: 0;
  z-index: 2;
  display: grid;
  place-items: center;
  font-size: 84px;
  color: rgba(255, 255, 255, 0.8);
  pointer-events: none;
}
.burst {
  position: absolute;
  z-index: 3;
  font-size: 64px;
  transform: translate(-50%, -50%);
  pointer-events: none;
  animation: burst 0.8s ease-out forwards;
}
@keyframes burst {
  0% {
    transform: translate(-50%, -50%) scale(0.3);
    opacity: 0;
  }
  25% {
    transform: translate(-50%, -60%) scale(1.2);
    opacity: 1;
  }
  100% {
    transform: translate(-50%, -140%) scale(1);
    opacity: 0;
  }
}
.rail {
  position: absolute;
  z-index: 4;
  right: 10px;
  bottom: calc(var(--inset) + 28px);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 18px;
}
.rail-avatar {
  position: relative;
  margin-bottom: 10px;
}
.follow-plus {
  position: absolute;
  left: 50%;
  bottom: -10px;
  transform: translateX(-50%);
  width: 22px;
  height: 22px;
  border-radius: 50%;
  background: var(--gold);
  color: #1a1020;
  display: grid;
  place-items: center;
  font-size: 14px;
}
.rail-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 3px;
  font-size: 32px;
  filter: drop-shadow(0 1px 4px rgba(0, 0, 0, 0.6));
  transition: transform 0.12s;
}
.rail-btn:active {
  transform: scale(0.88);
}
.rail-btn span {
  font-size: 12px;
  font-weight: 600;
}
.rail-btn.liked {
  color: var(--red);
}
.meta {
  position: absolute;
  z-index: 4;
  left: 14px;
  right: 84px;
  bottom: calc(var(--inset) + 22px);
  text-shadow: 0 1px 6px rgba(0, 0, 0, 0.7);
}
.meta-user {
  font-weight: 800;
  font-size: 16px;
}
.caption {
  margin-top: 6px;
  font-size: 14px;
  line-height: 1.4;
  word-break: break-word;
}
.tag {
  color: var(--gold);
  font-weight: 700;
}
.meta-time {
  margin-top: 6px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.7);
}
.progress {
  position: absolute;
  z-index: 5;
  left: 0;
  right: 0;
  bottom: var(--inset);
  height: 3px;
  background: rgba(255, 255, 255, 0.2);
}
.progress span {
  display: block;
  height: 100%;
  background: var(--grad);
}
.empty {
  position: absolute;
  inset: 0;
  display: grid;
  place-content: center;
  justify-items: center;
  gap: 14px;
  padding: 32px;
  text-align: center;
  color: var(--muted);
  line-height: 1.5;
}
.floating-back {
  position: absolute;
  z-index: 40;
  top: calc(env(safe-area-inset-top, 0px) + 12px);
  left: 12px;
  background: rgba(0, 0, 0, 0.45);
  color: #fff;
}

/* ---------- Menyu ya chini ---------- */
.nav {
  position: absolute;
  z-index: 20;
  left: 0;
  right: 0;
  bottom: 0;
  height: var(--nav-h);
  padding-bottom: env(safe-area-inset-bottom, 0px);
  display: flex;
  align-items: center;
  justify-content: space-around;
  background: rgba(11, 7, 16, 0.94);
  backdrop-filter: blur(12px);
  border-top: 1px solid var(--line);
}
.nav.clear {
  background: linear-gradient(transparent, rgba(0, 0, 0, 0.75));
  border-top-color: transparent;
}
.nav-btn {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  color: var(--muted);
  font-size: 24px;
}
.nav-btn small {
  font-size: 11px;
  font-weight: 600;
}
.nav-btn.on {
  color: var(--text);
}
.nav-btn.on small {
  color: var(--gold);
}
.nav-btn.special .nav-icon {
  width: 48px;
  height: 34px;
  border-radius: 12px;
  background: var(--grad);
  color: #1a1020;
  display: grid;
  place-items: center;
  box-shadow: -3px 0 0 var(--green), 3px 0 0 var(--red);
}

/* ---------- Gundua ---------- */
.searchbar {
  display: flex;
  align-items: center;
  gap: 8px;
  background: var(--surface);
  border: 1px solid var(--line);
  border-radius: 14px;
  padding: 0 8px 0 14px;
  font-size: 20px;
  color: var(--muted);
}
.searchbar input {
  flex: 1;
  background: none;
  border: 0;
  outline: none;
  padding: 13px 0;
  font-size: 15px;
}
.chips {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.chip {
  background: var(--surface2);
  padding: 8px 14px;
  border-radius: 999px;
  font-weight: 600;
  font-size: 14px;
}
.people {
  display: grid;
  gap: 10px;
}
.person {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}
.person-main {
  display: flex;
  align-items: center;
  gap: 12px;
  text-align: left;
  min-width: 0;
}
.person-main p {
  margin-top: 2px;
}

/* ---------- Gridi ya video ---------- */
.grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 3px;
}
.thumb {
  position: relative;
  aspect-ratio: 9 / 14;
  background: var(--surface);
  overflow: hidden;
}
.thumb video {
  width: 100%;
  height: 100%;
  object-fit: cover;
  pointer-events: none;
}
.thumb-empty {
  height: 100%;
  display: grid;
  place-items: center;
  font-size: 28px;
  color: var(--muted);
}
.thumb-likes {
  position: absolute;
  left: 6px;
  bottom: 6px;
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  font-weight: 700;
  text-shadow: 0 1px 4px rgba(0, 0, 0, 0.8);
}

/* ---------- Wasifu ---------- */
.back {
  position: absolute;
  top: 8px;
  left: 8px;
  z-index: 2;
}
.profile-head {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  padding-top: 16px;
  gap: 4px;
}
.profile-head h2 {
  margin-top: 10px;
  font-size: 20px;
}
.stats {
  display: flex;
  gap: 28px;
  margin: 16px 0 10px;
}
.stats div {
  display: flex;
  flex-direction: column;
}
.stats strong {
  font-size: 18px;
}
.stats span {
  font-size: 12px;
  color: var(--muted);
}
.bio {
  max-width: 300px;
  line-height: 1.45;
  margin-bottom: 8px;
}

/* ---------- Pakia ---------- */
.dropzone {
  width: 100%;
  aspect-ratio: 9 / 12;
  max-height: 55vh;
  border: 2px dashed var(--gold);
  border-radius: 18px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: var(--gold);
  background: rgba(255, 193, 69, 0.05);
}
.upload-preview {
  width: 100%;
  max-height: 55vh;
  border-radius: 18px;
  background: #000;
  margin-bottom: 8px;
}
.page > .btn.big {
  margin-top: 12px;
}

/* ---------- Maoni / dirisha la chini ---------- */
.sheet-backdrop {
  position: absolute;
  inset: 0;
  z-index: 60;
  background: rgba(0, 0, 0, 0.55);
  display: flex;
  align-items: flex-end;
}
.sheet {
  width: 100%;
  max-height: 75%;
  background: var(--surface);
  border-radius: 20px 20px 0 0;
  display: flex;
  flex-direction: column;
  animation: rise 0.22s ease-out;
}
.sheet.pad {
  padding: 18px 16px 22px;
}
@keyframes rise {
  from {
    transform: translateY(40px);
    opacity: 0;
  }
}
.sheet-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 8px 10px 16px;
  border-bottom: 1px solid var(--line);
}
.sheet-body {
  flex: 1;
  overflow-y: auto;
  padding: 12px 16px;
  min-height: 140px;
}
.comment {
  display: flex;
  gap: 10px;
  margin-bottom: 14px;
  font-size: 14px;
  line-height: 1.4;
}
.comment-user {
  font-weight: 700;
  font-size: 13px;
}
.comment-user .muted {
  font-weight: 400;
}
.sheet-input {
  display: flex;
  gap: 8px;
  padding: 10px 12px calc(10px + env(safe-area-inset-bottom, 0px));
  border-top: 1px solid var(--line);
}
.icon-btn.send {
  background: var(--grad);
  color: #1a1020;
  flex-shrink: 0;
}

/* ---------- Arifa fupi ---------- */
.toast {
  position: fixed;
  z-index: 100;
  left: 50%;
  bottom: 90px;
  transform: translateX(-50%);
  background: var(--surface2);
  color: var(--text);
  padding: 11px 18px;
  border-radius: 999px;
  font-size: 14px;
  font-weight: 600;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.5);
  animation: rise 0.2s ease-out;
}

@media (prefers-reduced-motion: reduce) {
  * {
    animation-duration: 0.01ms !important;
    transition-duration: 0.01ms !important;
  }
}
`;

// ===================== src/lib/validate.js =====================
// Uthibitishaji wa namba ya simu / barua pepe / jina la mtumiaji.

function normalizeIdentifier(raw) {
  const v = (raw || '').trim();
  if (!v) return null;

  if (v.includes('@')) {
    return /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(v)
      ? { type: 'email', value: v.toLowerCase() }
      : null;
  }

  let d = v.replace(/[\s\-()]/g, '');
  if (/^0\d{9}$/.test(d)) d = '+255' + d.slice(1); // 0712345678 -> +255712345678
  else if (/^255\d{9}$/.test(d)) d = '+' + d;
  else if (/^\+\d{9,15}$/.test(d)) {
    /* tayari ina msimbo wa nchi */
  } else return null;

  return { type: 'phone', value: d };
}

function validUsername(u) {
  return /^[a-z0-9_.]{3,20}$/.test(u);
}

function extractTags(text) {
  const found = (text || '').match(/#[\p{L}\p{N}_]+/gu) || [];
  return [...new Set(found.map((t) => t.slice(1).toLowerCase()))];
}

// ===================== src/lib/db.js =====================
// Hifadhi ya video zilizopakiwa (Blob) kwenye IndexedDB.
const DB_NAME = 'ngoni-media';
const STORE = 'videos';

function openDb() {
  return new Promise((resolve, reject) => {
    const req = indexedDB.open(DB_NAME, 1);
    req.onupgradeneeded = () => req.result.createObjectStore(STORE);
    req.onsuccess = () => resolve(req.result);
    req.onerror = () => reject(req.error);
  });
}

async function putBlob(key, blob) {
  const db = await openDb();
  return new Promise((resolve, reject) => {
    const tx = db.transaction(STORE, 'readwrite');
    tx.objectStore(STORE).put(blob, key);
    tx.oncomplete = () => {
      db.close();
      resolve();
    };
    tx.onerror = () => reject(tx.error);
    tx.onabort = () => reject(tx.error);
  });
}

async function getBlob(key) {
  const db = await openDb();
  return new Promise((resolve, reject) => {
    const tx = db.transaction(STORE, 'readonly');
    const req = tx.objectStore(STORE).get(key);
    req.onsuccess = () => {
      db.close();
      resolve(req.result || null);
    };
    req.onerror = () => reject(req.error);
  });
}

// ===================== src/lib/api.js =====================
// OTP: hali ya majaribio (bila seva) au seva halisi (/api/otp/*).
// true = OTP ya majaribio (msimbo unaonyeshwa kwenye skrini). Weka false ukiwa na seva ya OTP.
const DEMO = true;
const API_BASE = ''; // mfano: 'https://seva-yako.com'

const demoStore = new Map();
const delay = (ms) => new Promise((r) => setTimeout(r, ms));

function randomCode() {
  const a = new Uint32Array(1);
  crypto.getRandomValues(a);
  return String(100000 + (a[0] % 900000));
}

async function post(path, body) {
  let res;
  try {
    res = await fetch(`${API_BASE}${path}`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(body),
    });
  } catch {
    throw new Error('Hakuna mtandao au seva haipatikani. Jaribu tena.');
  }
  const data = await res.json().catch(() => ({}));
  if (!res.ok) throw new Error(data.error || 'Kuna hitilafu. Jaribu tena.');
  return data;
}

async function sendOtp(identifier) {
  if (DEMO) {
    await delay(500);
    const code = randomCode();
    demoStore.set(identifier.value, { code, expires: Date.now() + 5 * 60 * 1000, tries: 0 });
    return { demoCode: code };
  }
  await post('/api/otp/send', { identifier: identifier.value });
  return {};
}

async function verifyOtp(identifier, code) {
  if (DEMO) {
    await delay(400);
    const entry = demoStore.get(identifier.value);
    if (!entry) throw new Error('Omba msimbo mpya.');
    if (Date.now() > entry.expires) {
      demoStore.delete(identifier.value);
      throw new Error('Msimbo umeisha muda. Omba mwingine.');
    }
    entry.tries += 1;
    if (entry.tries > 5) {
      demoStore.delete(identifier.value);
      throw new Error('Umejaribu mara nyingi. Omba msimbo mpya.');
    }
    if (entry.code !== code) throw new Error('Msimbo si sahihi.');
    demoStore.delete(identifier.value);
    return true;
  }
  await post('/api/otp/verify', { identifier: identifier.value, code });
  return true;
}

// ===================== src/lib/store.js =====================
const KEY = 'ngoni:v1';
const COLORS = ['#FFC145', '#10C98F', '#FF5A5F', '#7C6CFF', '#FF8A3D', '#2EC4F1'];
const uid = () => Math.random().toString(36).slice(2, 10) + Date.now().toString(36);

const SAMPLE = 'https://storage.googleapis.com/gtv-videos-bucket/sample/';

function seed() {
  const now = Date.now();
  const H = 3600 * 1000;
  const users = [
    { id: 'u_amani', username: 'amani.dance', name: 'Amani Dance', bio: 'Ngoma za Pwani 🌴 | Dar es Salaam', color: COLORS[0], identifier: null, createdAt: now },
    { id: 'u_zawadi', username: 'zawadi_chef', name: 'Zawadi Mapishi', bio: 'Mapishi ya nyumbani kwa kila mtu 🍲', color: COLORS[1], identifier: null, createdAt: now },
    { id: 'u_juma', username: 'juma.comedy', name: 'Juma Vichekesho', bio: 'Kucheka ni dawa 😂', color: COLORS[2], identifier: null, createdAt: now },
    { id: 'u_neema', username: 'neema.safari', name: 'Neema Safari', bio: 'Tanzania ni nzuri 🦁 Serengeti | Zanzibar', color: COLORS[3], identifier: null, createdAt: now },
  ];
  const mk = (id, userId, file, caption, hoursAgo, likes, shares) => ({
    id,
    userId,
    src: SAMPLE + file,
    blobId: null,
    caption,
    tags: extractTags(caption),
    createdAt: now - hoursAgo * H,
    likes,
    shares,
  });
  const videos = [
    mk('v1', 'u_amani', 'ForBiggerBlazes.mp4', 'Ngoma ya Pwani leo jioni 🔥 #ngoma #pwani #dar', 1, ['u_zawadi', 'u_juma', 'u_neema'], 4),
    mk('v2', 'u_zawadi', 'ForBiggerFun.mp4', 'Pilau ya Zanzibar hatua kwa hatua 🍚 #mapishi #pilau #zanzibar', 3, ['u_amani', 'u_juma'], 9),
    mk('v3', 'u_juma', 'ForBiggerMeltdowns.mp4', 'Nikiambiwa kuna foleni Morogoro Road 😂 #vichekesho #dar', 6, ['u_amani'], 2),
    mk('v4', 'u_neema', 'ForBiggerEscapes.mp4', 'Machweo ya kuvutia Serengeti 🦁 #safari #serengeti #tanzania', 9, ['u_amani', 'u_zawadi', 'u_juma'], 12),
    mk('v5', 'u_amani', 'ForBiggerJoyrides.mp4', 'Mazoezi ya asubuhi na timu yangu 💃 #ngoma #mazoezi', 14, [], 0),
  ];
  const comments = [
    { id: 'c1', videoId: 'v1', userId: 'u_zawadi', text: 'Moto sana! 🔥🔥', createdAt: now - 0.5 * H },
    { id: 'c2', videoId: 'v4', userId: 'u_juma', text: 'Tanzania ni nzuri kweli 😍', createdAt: now - 5 * H },
  ];
  return { users, videos, comments, follows: [], session: null };
}

const EMPTY = { users: [], videos: [], comments: [], follows: [], session: null };

function load() {
  try {
    const raw = localStorage.getItem(KEY);
    if (raw) return { ...EMPTY, ...JSON.parse(raw) };
  } catch {
    /* hifadhi imeharibika — anza upya */
  }
  return seed();
}

let state = load();
const listeners = new Set();

function commit(next) {
  state = next;
  try {
    localStorage.setItem(KEY, JSON.stringify(state));
  } catch {
    /* nafasi imejaa au imezuiwa */
  }
  listeners.forEach((l) => l());
}

const subscribe = (l) => {
  listeners.add(l);
  return () => listeners.delete(l);
};
const getSnapshot = () => state;

const useStore = () => useSyncExternalStore(subscribe, getSnapshot);
const getState = () => state;

const findUserByIdentifier = (value) => state.users.find((u) => u.identifier === value) || null;

function counts(s, userId) {
  return {
    followers: s.follows.filter((f) => f.to === userId).length,
    following: s.follows.filter((f) => f.from === userId).length,
    likes: s.videos.filter((v) => v.userId === userId).reduce((n, v) => n + v.likes.length, 0),
  };
}

const actions = {
  setSession(userId) {
    commit({ ...state, session: userId });
  },

  logout() {
    commit({ ...state, session: null });
  },

  createUser({ identifier, username, name }) {
    const u = (username || '').trim().toLowerCase();
    if (!validUsername(u)) throw new Error('Jina la mtumiaji liwe na herufi 3–20 (a-z, 0-9, _ au .).');
    if (state.users.some((x) => x.username === u)) throw new Error('Jina hili tayari limechukuliwa.');
    if (state.users.some((x) => x.identifier === identifier)) throw new Error('Akaunti hii tayari ipo. Ingia.');
    const user = {
      id: 'u_' + uid(),
      username: u,
      name: (name || '').trim().slice(0, 30) || u,
      bio: '',
      color: COLORS[Math.floor(Math.random() * COLORS.length)],
      identifier,
      createdAt: Date.now(),
    };
    commit({ ...state, users: [...state.users, user], session: user.id });
    return user;
  },

  updateProfile({ name, bio }) {
    const me = state.session;
    if (!me) return;
    commit({
      ...state,
      users: state.users.map((u) =>
        u.id === me
          ? { ...u, name: (name || '').trim().slice(0, 30) || u.username, bio: (bio || '').trim().slice(0, 120) }
          : u
      ),
    });
  },

  toggleLike(videoId) {
    const me = state.session;
    if (!me) return;
    commit({
      ...state,
      videos: state.videos.map((v) =>
        v.id !== videoId
          ? v
          : { ...v, likes: v.likes.includes(me) ? v.likes.filter((x) => x !== me) : [...v.likes, me] }
      ),
    });
  },

  addComment(videoId, text) {
    const me = state.session;
    const t = (text || '').trim().slice(0, 200);
    if (!me || !t) return;
    commit({
      ...state,
      comments: [...state.comments, { id: 'c_' + uid(), videoId, userId: me, text: t, createdAt: Date.now() }],
    });
  },

  toggleFollow(userId) {
    const me = state.session;
    if (!me || me === userId) return;
    const exists = state.follows.some((f) => f.from === me && f.to === userId);
    commit({
      ...state,
      follows: exists
        ? state.follows.filter((f) => !(f.from === me && f.to === userId))
        : [...state.follows, { from: me, to: userId }],
    });
  },

  share(videoId) {
    commit({
      ...state,
      videos: state.videos.map((v) => (v.id === videoId ? { ...v, shares: v.shares + 1 } : v)),
    });
  },

  async addVideo({ file, caption }) {
    const me = state.session;
    if (!me) throw new Error('Ingia kwanza.');
    const id = 'v_' + uid();
    await putBlob(id, file);
    const text = (caption || '').trim().slice(0, 150);
    const video = {
      id,
      userId: me,
      src: null,
      blobId: id,
      caption: text,
      tags: extractTags(text),
      createdAt: Date.now(),
      likes: [],
      shares: 0,
    };
    commit({ ...state, videos: [video, ...state.videos] });
    return video;
  },
};

// Hutoa URL ya video: ya mtandaoni, au Blob iliyohifadhiwa kwenye IndexedDB.
function useVideoSrc(video) {
  const [src, setSrc] = useState(video.src || null);
  const [failed, setFailed] = useState(false);

  useEffect(() => {
    if (video.src) {
      setSrc(video.src);
      setFailed(false);
      return undefined;
    }
    let alive = true;
    let url = null;
    getBlob(video.blobId)
      .then((blob) => {
        if (!alive) return;
        if (blob) {
          url = URL.createObjectURL(blob);
          setSrc(url);
          setFailed(false);
        } else setFailed(true);
      })
      .catch(() => alive && setFailed(true));
    return () => {
      alive = false;
      if (url) URL.revokeObjectURL(url);
    };
  }, [video.id, video.src, video.blobId]);

  return { src, failed, setFailed };
}

// ===================== src/components/Icons.jsx =====================
const base = {
  width: '1em',
  height: '1em',
  viewBox: '0 0 24 24',
  fill: 'none',
  stroke: 'currentColor',
  strokeWidth: 2,
  strokeLinecap: 'round',
  strokeLinejoin: 'round',
  'aria-hidden': true,
};

const Heart = ({ filled, ...p }) => (
  <svg {...base} {...p} fill={filled ? 'currentColor' : 'none'}>
    <path d="M20.8 4.6a5.5 5.5 0 0 0-7.8 0L12 5.7l-1-1.1a5.5 5.5 0 0 0-7.8 7.8l1 1.1L12 21l7.8-7.5 1-1.1a5.5 5.5 0 0 0 0-7.8z" />
  </svg>
);
const Comment = (p) => (
  <svg {...base} {...p}>
    <path d="M21 11.5a8.4 8.4 0 0 1-9 8.4 8.5 8.5 0 0 1-3.8-.9L3 21l1.9-5.2A8.4 8.4 0 1 1 21 11.5z" />
  </svg>
);
const Share = (p) => (
  <svg {...base} {...p}>
    <path d="M4 12v7a1 1 0 0 0 1 1h14a1 1 0 0 0 1-1v-7" />
    <path d="M16 6l-4-4-4 4" />
    <path d="M12 2v13" />
  </svg>
);
const HomeIcon = (p) => (
  <svg {...base} {...p}>
    <path d="M3 11l9-8 9 8" />
    <path d="M5 10v10h14V10" />
  </svg>
);
const Search = (p) => (
  <svg {...base} {...p}>
    <circle cx="11" cy="11" r="7" />
    <path d="M21 21l-4.35-4.35" />
  </svg>
);
const User = (p) => (
  <svg {...base} {...p}>
    <circle cx="12" cy="8" r="4" />
    <path d="M4 21a8 8 0 0 1 16 0" />
  </svg>
);
const Plus = (p) => (
  <svg {...base} {...p}>
    <path d="M12 5v14M5 12h14" />
  </svg>
);
const VolumeOn = (p) => (
  <svg {...base} {...p}>
    <path d="M11 5L6 9H3v6h3l5 4z" />
    <path d="M15.5 8.5a5 5 0 0 1 0 7" />
    <path d="M18.5 5.5a9 9 0 0 1 0 13" />
  </svg>
);
const VolumeOff = (p) => (
  <svg {...base} {...p}>
    <path d="M11 5L6 9H3v6h3l5 4z" />
    <path d="M22 9l-6 6M16 9l6 6" />
  </svg>
);
const Back = (p) => (
  <svg {...base} {...p}>
    <path d="M15 18l-6-6 6-6" />
  </svg>
);
const Play = (p) => (
  <svg {...base} {...p} fill="currentColor" stroke="none">
    <path d="M7 4l13 8-13 8z" />
  </svg>
);
const Close = (p) => (
  <svg {...base} {...p}>
    <path d="M18 6L6 18M6 6l12 12" />
  </svg>
);
const Send = (p) => (
  <svg {...base} {...p}>
    <path d="M22 2L11 13" />
    <path d="M22 2l-7 20-4-9-9-4z" />
  </svg>
);
const Film = (p) => (
  <svg {...base} {...p}>
    <rect x="3" y="5" width="18" height="14" rx="2" />
    <path d="M10 9l5 3-5 3z" />
  </svg>
);

// ===================== src/components/ui.jsx =====================
const ToastCtx = createContext(() => {});

function ToastProvider({ children }) {
  const [msg, setMsg] = useState(null);
  const timer = useRef(null);

  const toast = useCallback((m) => {
    setMsg(m);
    clearTimeout(timer.current);
    timer.current = setTimeout(() => setMsg(null), 2200);
  }, []);

  useEffect(() => () => clearTimeout(timer.current), []);

  return (
    <ToastCtx.Provider value={toast}>
      {children}
      {msg && (
        <div className="toast" role="status">
          {msg}
        </div>
      )}
    </ToastCtx.Provider>
  );
}

const useToast = () => useContext(ToastCtx);

function Avatar({ user, size = 40 }) {
  const letter = (user?.name || user?.username || '?').trim().charAt(0).toUpperCase();
  return (
    <div className="avatar" style={{ width: size, height: size, background: user?.color || '#444', fontSize: size * 0.42 }}>
      {letter}
    </div>
  );
}

function Logo({ size = 72 }) {
  return (
    <div className="logo" style={{ width: size, height: size, fontSize: size * 0.55 }} aria-label="Ngoni">
      N
    </div>
  );
}

function fmt(n) {
  if (n >= 1e6) return (n / 1e6).toFixed(1).replace(/\.0$/, '') + 'M';
  if (n >= 1e3) return (n / 1e3).toFixed(1).replace(/\.0$/, '') + 'K';
  return String(n);
}

function timeAgo(ts) {
  const s = Math.max(0, Math.floor((Date.now() - ts) / 1000));
  if (s < 60) return 'sasa hivi';
  const m = Math.floor(s / 60);
  if (m < 60) return `dakika ${m} zilizopita`;
  const h = Math.floor(m / 60);
  if (h < 24) return `saa ${h} zilizopita`;
  const d = Math.floor(h / 24);
  if (d < 30) return `siku ${d} zilizopita`;
  return new Date(ts).toLocaleDateString('sw-TZ');
}

// ===================== src/components/Auth.jsx =====================
function Auth() {
  const [step, setStep] = useState('welcome'); // welcome | ident | otp | profile
  const [raw, setRaw] = useState('');
  const [ident, setIdent] = useState(null);
  const [code, setCode] = useState('');
  const [username, setUsername] = useState('');
  const [name, setName] = useState('');
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const [demoCode, setDemoCode] = useState(null);
  const [cooldown, setCooldown] = useState(0);

  useEffect(() => {
    if (cooldown <= 0) return undefined;
    const t = setTimeout(() => setCooldown((c) => c - 1), 1000);
    return () => clearTimeout(t);
  }, [cooldown]);

  async function send(n) {
    setBusy(true);
    setError('');
    try {
      const r = await sendOtp(n);
      setIdent(n);
      setDemoCode(r.demoCode || null);
      setCode('');
      setCooldown(60);
      setStep('otp');
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  function submitIdent(e) {
    e.preventDefault();
    const n = normalizeIdentifier(raw);
    if (!n) {
      setError('Weka namba sahihi ya simu (mfano 0712345678) au barua pepe sahihi.');
      return;
    }
    send(n);
  }

  async function check(value) {
    if (busy) return;
    setBusy(true);
    setError('');
    try {
      await verifyOtp(ident, value);
      const existing = findUserByIdentifier(ident.value);
      if (existing) actions.setSession(existing.id);
      else setStep('profile');
    } catch (err) {
      setError(err.message);
      setCode('');
    } finally {
      setBusy(false);
    }
  }

  function onCode(e) {
    const v = e.target.value.replace(/\D/g, '').slice(0, 6);
    setCode(v);
    if (v.length === 6) check(v);
  }

  function submitProfile(e) {
    e.preventDefault();
    setError('');
    const u = username.trim().toLowerCase().replace(/^@/, '');
    if (!validUsername(u)) {
      setError('Jina la mtumiaji liwe na herufi 3–20 (a-z, 0-9, _ au .).');
      return;
    }
    try {
      actions.createUser({ identifier: ident.value, username: u, name });
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <div className="auth">
      <div className="auth-inner">
        <Logo size={84} />
        <h1 className="wordmark">Ngoni</h1>
        <div className="kente" />

        {step === 'welcome' && (
          <>
            <p className="tagline">Onyesha kipaji chako. Tazama, cheka, shiriki — Ngoni ni yako.</p>
            <button className="btn primary big" onClick={() => setStep('ident')}>
              Anza sasa
            </button>
            <p className="fine">Kwa kuendelea, unakubali masharti na sera ya faragha ya Ngoni.</p>
          </>
        )}

        {step === 'ident' && (
          <form onSubmit={submitIdent} className="form">
            <h2>Karibu! Ingia au jisajili</h2>
            <label htmlFor="ident">Namba ya simu au barua pepe</label>
            <input
              id="ident"
              className="input"
              value={raw}
              onChange={(e) => setRaw(e.target.value)}
              placeholder="0712 345 678 au jina@mfano.com"
              autoComplete="username"
              inputMode="email"
              autoFocus
            />
            {error && <p className="error">{error}</p>}
            <button className="btn primary big" disabled={busy}>
              {busy ? 'Inatuma…' : 'Tuma msimbo wa OTP'}
            </button>
            <button type="button" className="btn ghost" onClick={() => setStep('welcome')}>
              Rudi
            </button>
          </form>
        )}

        {step === 'otp' && (
          <div className="form">
            <h2>Weka msimbo wa OTP</h2>
            <p className="muted">
              Tumetuma msimbo wa tarakimu 6 kwa <strong>{ident.value}</strong>
            </p>
            {demoCode && (
              <p className="demo">
                Hali ya majaribio — msimbo wako ni <strong>{demoCode}</strong>
              </p>
            )}
            <input
              className="input otp"
              value={code}
              onChange={onCode}
              inputMode="numeric"
              autoComplete="one-time-code"
              placeholder="······"
              maxLength={6}
              autoFocus
              disabled={busy}
              aria-label="Msimbo wa OTP"
            />
            {error && <p className="error">{error}</p>}
            <button className="btn ghost" disabled={cooldown > 0 || busy} onClick={() => send(ident)}>
              {cooldown > 0 ? `Tuma tena baada ya sekunde ${cooldown}` : 'Tuma msimbo tena'}
            </button>
            <button
              className="btn ghost"
              onClick={() => {
                setError('');
                setStep('ident');
              }}
            >
              Badili namba / barua pepe
            </button>
          </div>
        )}

        {step === 'profile' && (
          <form onSubmit={submitProfile} className="form">
            <h2>Tengeneza wasifu wako</h2>
            <label htmlFor="un">Jina la mtumiaji</label>
            <input
              id="un"
              className="input"
              value={username}
              onChange={(e) => setUsername(e.target.value.toLowerCase())}
              placeholder="mfano: amani.dance"
              maxLength={20}
              autoCapitalize="none"
              autoFocus
            />
            <label htmlFor="nm">Jina la kuonyeshwa</label>
            <input
              id="nm"
              className="input"
              value={name}
              onChange={(e) => setName(e.target.value)}
              placeholder="Jina lako"
              maxLength={30}
            />
            {error && <p className="error">{error}</p>}
            <button className="btn primary big">Maliza usajili</button>
          </form>
        )}
      </div>
    </div>
  );
}

// ===================== src/components/Comments.jsx =====================
function Comments({ video, onClose, onProfile }) {
  const s = useStore();
  const [text, setText] = useState('');
  const list = s.comments.filter((c) => c.videoId === video.id).sort((a, b) => b.createdAt - a.createdAt);

  function submit(e) {
    e.preventDefault();
    if (!text.trim()) return;
    actions.addComment(video.id, text);
    setText('');
  }

  return (
    <div className="sheet-backdrop" onClick={onClose}>
      <div className="sheet" onClick={(e) => e.stopPropagation()} role="dialog" aria-label="Maoni">
        <header className="sheet-head">
          <strong>Maoni {list.length}</strong>
          <button className="icon-btn" onClick={onClose} aria-label="Funga">
            <Close />
          </button>
        </header>
        <div className="sheet-body">
          {list.length === 0 && <p className="muted center">Bado hakuna maoni. Kuwa wa kwanza!</p>}
          {list.map((c) => {
            const u = s.users.find((x) => x.id === c.userId);
            return (
              <div className="comment" key={c.id}>
                <button onClick={() => u && onProfile?.(u.id)} aria-label={`Wasifu wa ${u?.username}`}>
                  <Avatar user={u} size={34} />
                </button>
                <div>
                  <p className="comment-user">
                    @{u?.username || 'mtumiaji'} <span className="muted">· {timeAgo(c.createdAt)}</span>
                  </p>
                  <p>{c.text}</p>
                </div>
              </div>
            );
          })}
        </div>
        <form className="sheet-input" onSubmit={submit}>
          <input
            className="input"
            value={text}
            onChange={(e) => setText(e.target.value)}
            placeholder="Andika maoni…"
            maxLength={200}
          />
          <button className="icon-btn send" disabled={!text.trim()} aria-label="Tuma">
            <Send />
          </button>
        </form>
      </div>
    </div>
  );
}

// ===================== src/components/Feed.jsx =====================
function Caption({ text, onTag }) {
  if (!text) return null;
  const parts = text.split(/(#[\p{L}\p{N}_]+)/gu);
  return (
    <p className="caption">
      {parts.map((p, i) =>
        p.startsWith('#') ? (
          <button key={i} className="tag" onClick={() => onTag?.(p.slice(1).toLowerCase())}>
            {p}
          </button>
        ) : (
          <span key={i}>{p}</span>
        )
      )}
    </p>
  );
}

function VideoCard({ video, enabled, muted, onToggleMute, onProfile, onTag, onComments }) {
  const s = useStore();
  const toast = useToast();
  const me = s.session;
  const author = s.users.find((u) => u.id === video.userId);
  const commentCount = s.comments.filter((c) => c.videoId === video.id).length;
  const following = s.follows.some((f) => f.from === me && f.to === video.userId);
  const liked = video.likes.includes(me);

  const cardRef = useRef(null);
  const vref = useRef(null);
  const lastTap = useRef(0);
  const tapTimer = useRef(null);
  const { src, failed, setFailed } = useVideoSrc(video);
  const [visible, setVisible] = useState(false);
  const [paused, setPaused] = useState(false);
  const [progress, setProgress] = useState(0);
  const [bursts, setBursts] = useState([]);

  // Tambua kama kadi inaonekana kwa kiwango cha kutosha.
  useEffect(() => {
    const el = cardRef.current;
    if (!el) return undefined;
    const io = new IntersectionObserver(
      ([entry]) => {
        const vis = entry.intersectionRatio >= 0.7;
        setVisible(vis);
        if (!vis) setPaused(false);
      },
      { threshold: [0, 0.7, 1] }
    );
    io.observe(el);
    return () => io.disconnect();
  }, []);

  // Cheza / simamisha.
  useEffect(() => {
    const v = vref.current;
    if (!v || !src) return;
    if (visible && enabled && !paused) {
      const p = v.play();
      if (p && p.catch) p.catch(() => {});
    } else {
      v.pause();
      if (!visible) {
        try {
          v.currentTime = 0;
        } catch {
          /* bado haijapakia */
        }
      }
    }
  }, [visible, enabled, paused, src]);

  useEffect(() => () => clearTimeout(tapTimer.current), []);

  function onTap(e) {
    const now = Date.now();
    const rect = e.currentTarget.getBoundingClientRect();
    const x = e.clientX - rect.left;
    const y = e.clientY - rect.top;
    if (now - lastTap.current < 280) {
      clearTimeout(tapTimer.current);
      lastTap.current = 0;
      if (!liked) actions.toggleLike(video.id);
      setBursts((b) => [...b, { id: now, x, y }]);
      setTimeout(() => setBursts((b) => b.filter((i) => i.id !== now)), 800);
    } else {
      lastTap.current = now;
      tapTimer.current = setTimeout(() => setPaused((p) => !p), 280);
    }
  }

  async function share() {
    const url = `${location.origin}${location.pathname}?v=${video.id}`;
    try {
      if (navigator.share) {
        await navigator.share({ title: 'Ngoni', text: video.caption || 'Tazama video hii kwenye Ngoni', url });
      } else {
        await navigator.clipboard.writeText(url);
        toast('Kiungo kimenakiliwa');
      }
      actions.share(video.id);
    } catch {
      /* mtumiaji ameghairi au kivinjari kimekataa */
    }
  }

  return (
    <section className="card" ref={cardRef}>
      {src && !failed ? (
        <video
          ref={vref}
          src={src}
          loop
          playsInline
          muted={muted}
          preload="metadata"
          onTimeUpdate={(e) => {
            const v = e.currentTarget;
            if (v.duration) setProgress(v.currentTime / v.duration);
          }}
          onError={() => setFailed(true)}
        />
      ) : (
        <div className="video-missing">
          <Film style={{ fontSize: 48 }} />
          <p>{failed ? 'Video haipatikani' : 'Inapakia…'}</p>
        </div>
      )}

      <div className="tap" onClick={onTap} />
      {paused && (
        <div className="pause-icon">
          <Play />
        </div>
      )}
      {bursts.map((b) => (
        <span key={b.id} className="burst" style={{ left: b.x, top: b.y }}>
          ❤️
        </span>
      ))}

      <div className="rail">
        <div className="rail-avatar">
          <button onClick={() => onProfile?.(video.userId)} aria-label={`Wasifu wa ${author?.username}`}>
            <Avatar user={author} size={48} />
          </button>
          {me !== video.userId && !following && (
            <button className="follow-plus" onClick={() => actions.toggleFollow(video.userId)} aria-label="Fuata">
              <Plus />
            </button>
          )}
        </div>
        <button
          className={`rail-btn ${liked ? 'liked' : ''}`}
          onClick={() => actions.toggleLike(video.id)}
          aria-pressed={liked}
          aria-label="Penda"
        >
          <Heart filled={liked} />
          <span>{fmt(video.likes.length)}</span>
        </button>
        <button className="rail-btn" onClick={() => onComments(video.id)} aria-label="Maoni">
          <Comment />
          <span>{fmt(commentCount)}</span>
        </button>
        <button className="rail-btn" onClick={share} aria-label="Shiriki">
          <Share />
          <span>{fmt(video.shares)}</span>
        </button>
        <button className="rail-btn" onClick={onToggleMute} aria-label={muted ? 'Washa sauti' : 'Zima sauti'}>
          {muted ? <VolumeOff /> : <VolumeOn />}
          <span>{muted ? 'Kimya' : 'Sauti'}</span>
        </button>
      </div>

      <div className="meta">
        <button className="meta-user" onClick={() => onProfile?.(video.userId)}>
          @{author?.username || 'mtumiaji'}
        </button>
        <Caption text={video.caption} onTag={onTag} />
        <p className="meta-time">{timeAgo(video.createdAt)}</p>
      </div>

      <div className="progress">
        <span style={{ width: `${progress * 100}%` }} />
      </div>
    </section>
  );
}

function Feed({
  videos,
  startIndex = 0,
  inset = 0,
  enabled = true,
  onProfile,
  onTag,
  emptyText = 'Hakuna video bado.',
}) {
  const ref = useRef(null);
  const [muted, setMuted] = useState(true);
  const [commentsFor, setCommentsFor] = useState(null);

  useLayoutEffect(() => {
    const el = ref.current;
    if (el && startIndex > 0) el.scrollTop = startIndex * el.clientHeight;
  }, []); // eslint-disable-line react-hooks/exhaustive-deps

  if (!videos.length) {
    return (
      <div className="empty">
        <Film style={{ fontSize: 56 }} />
        <p>{emptyText}</p>
      </div>
    );
  }

  const cv = videos.find((v) => v.id === commentsFor);

  return (
    <>
      <div className="feed" ref={ref} style={{ '--inset': `${inset}px` }}>
        {videos.map((v) => (
          <VideoCard
            key={v.id}
            video={v}
            enabled={enabled && !commentsFor}
            muted={muted}
            onToggleMute={() => setMuted((m) => !m)}
            onProfile={onProfile}
            onTag={onTag}
            onComments={setCommentsFor}
          />
        ))}
      </div>
      {cv && <Comments video={cv} onClose={() => setCommentsFor(null)} onProfile={onProfile} />}
    </>
  );
}

// ===================== src/components/Home.jsx =====================
function Home({ enabled, onProfile, onTag }) {
  const s = useStore();
  const [tab, setTab] = useState('foryou');

  const followingIds = useMemo(
    () => new Set(s.follows.filter((f) => f.from === s.session).map((f) => f.to)),
    [s.follows, s.session]
  );

  const videos = useMemo(() => {
    const all = [...s.videos].sort((a, b) => b.createdAt - a.createdAt);
    return tab === 'foryou' ? all : all.filter((v) => followingIds.has(v.userId));
  }, [s.videos, tab, followingIds]);

  return (
    <>
      <div className="feed-tabs">
        <button className={tab === 'following' ? 'on' : ''} onClick={() => setTab('following')}>
          Unaowafuata
        </button>
        <button className={tab === 'foryou' ? 'on' : ''} onClick={() => setTab('foryou')}>
          Kwa Ajili Yako
        </button>
      </div>
      <Feed
        key={tab}
        videos={videos}
        inset={64}
        enabled={enabled}
        onProfile={onProfile}
        onTag={onTag}
        emptyText="Bado humfuati mtu yeyote. Nenda kwenye Gundua upate waundaji wa kufuata."
      />
    </>
  );
}

// ===================== src/components/VideoGrid.jsx =====================
function Thumb({ video, onClick }) {
  const { src, failed } = useVideoSrc(video);
  const url = src && !failed ? (video.src ? `${src}#t=0.6` : src) : null;
  return (
    <button className="thumb" onClick={onClick} aria-label={video.caption || 'Video'}>
      {url ? (
        <video src={url} muted playsInline preload="metadata" />
      ) : (
        <div className="thumb-empty">
          <Film />
        </div>
      )}
      <span className="thumb-likes">
        <Heart /> {fmt(video.likes.length)}
      </span>
    </button>
  );
}

function VideoGrid({ videos, onOpen, emptyText = 'Hakuna video.' }) {
  if (!videos.length) return <p className="muted center pad">{emptyText}</p>;
  return (
    <div className="grid">
      {videos.map((v, i) => (
        <Thumb key={v.id} video={v} onClick={() => onOpen(videos, i)} />
      ))}
    </div>
  );
}

// ===================== src/components/Discover.jsx =====================
function Discover({ query, setQuery, onProfile, onOpenVideos }) {
  const s = useStore();
  const q = query.trim().toLowerCase().replace(/^[#@]/, '');

  const trending = useMemo(() => {
    const map = new Map();
    s.videos.forEach((v) => v.tags.forEach((t) => map.set(t, (map.get(t) || 0) + 1 + v.likes.length)));
    return [...map.entries()].sort((a, b) => b[1] - a[1]).slice(0, 8).map(([t]) => t);
  }, [s.videos]);

  const suggested = useMemo(() => {
    const followed = new Set(s.follows.filter((f) => f.from === s.session).map((f) => f.to));
    return s.users
      .filter((u) => u.id !== s.session && !followed.has(u.id))
      .sort((a, b) => counts(s, b.id).followers - counts(s, a.id).followers)
      .slice(0, 6);
  }, [s]);

  const results = useMemo(() => {
    if (!q) return null;
    const users = s.users.filter((u) => u.username.includes(q) || u.name.toLowerCase().includes(q));
    const videos = s.videos.filter((v) => v.caption.toLowerCase().includes(q) || v.tags.some((t) => t.includes(q)));
    return { users, videos };
  }, [q, s.users, s.videos]);

  const allVideos = useMemo(() => [...s.videos].sort((a, b) => b.likes.length - a.likes.length), [s.videos]);

  return (
    <div className="page">
      <div className="searchbar">
        <Search />
        <input
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          placeholder="Tafuta watu, video au #hashtag"
          aria-label="Tafuta"
        />
        {query && (
          <button className="icon-btn" onClick={() => setQuery('')} aria-label="Futa">
            <Close />
          </button>
        )}
      </div>

      {!results && (
        <>
          <h3 className="section">Maarufu sasa</h3>
          <div className="chips">
            {trending.map((t) => (
              <button key={t} className="chip" onClick={() => setQuery('#' + t)}>
                #{t}
              </button>
            ))}
          </div>

          {suggested.length > 0 && (
            <>
              <h3 className="section">Waundaji wa kufuata</h3>
              <div className="people">
                {suggested.map((u) => (
                  <PersonRow key={u.id} user={u} onProfile={onProfile} />
                ))}
              </div>
            </>
          )}

          <h3 className="section">Video zinazopendwa</h3>
          <VideoGrid videos={allVideos} onOpen={onOpenVideos} />
        </>
      )}

      {results && (
        <>
          {results.users.length > 0 && (
            <>
              <h3 className="section">Watu</h3>
              <div className="people">
                {results.users.map((u) => (
                  <PersonRow key={u.id} user={u} onProfile={onProfile} />
                ))}
              </div>
            </>
          )}
          <h3 className="section">Video</h3>
          <VideoGrid videos={results.videos} onOpen={onOpenVideos} emptyText="Hakuna video zilizopatikana." />
        </>
      )}
    </div>
  );
}

function PersonRow({ user, onProfile }) {
  const s = useStore();
  const following = s.follows.some((f) => f.from === s.session && f.to === user.id);
  const c = counts(s, user.id);
  return (
    <div className="person">
      <button className="person-main" onClick={() => onProfile(user.id)}>
        <Avatar user={user} size={46} />
        <div>
          <strong>@{user.username}</strong>
          <p className="muted small">
            {user.name} · wafuasi {fmt(c.followers)}
          </p>
        </div>
      </button>
      {user.id !== s.session && (
        <button className={`btn small ${following ? 'ghost' : 'primary'}`} onClick={() => actions.toggleFollow(user.id)}>
          {following ? 'Unamfuata' : 'Fuata'}
        </button>
      )}
    </div>
  );
}

// ===================== src/components/Profile.jsx =====================
function EditProfile({ user, onClose }) {
  const [name, setName] = useState(user.name);
  const [bio, setBio] = useState(user.bio || '');

  function save(e) {
    e.preventDefault();
    actions.updateProfile({ name, bio });
    onClose();
  }

  return (
    <div className="sheet-backdrop" onClick={onClose}>
      <form className="sheet pad" onClick={(e) => e.stopPropagation()} onSubmit={save}>
        <h3>Hariri wasifu</h3>
        <label htmlFor="en">Jina</label>
        <input id="en" className="input" value={name} onChange={(e) => setName(e.target.value)} maxLength={30} />
        <label htmlFor="eb">Maelezo yako</label>
        <textarea
          id="eb"
          className="input"
          rows={3}
          value={bio}
          onChange={(e) => setBio(e.target.value)}
          maxLength={120}
        />
        <div className="row">
          <button type="button" className="btn ghost" onClick={onClose}>
            Ghairi
          </button>
          <button className="btn primary">Hifadhi</button>
        </div>
      </form>
    </div>
  );
}

function Profile({ userId, onBack, onOpenVideos }) {
  const s = useStore();
  const [editing, setEditing] = useState(false);
  const user = s.users.find((u) => u.id === userId);

  if (!user) {
    return (
      <div className="page">
        {onBack && (
          <button className="icon-btn back" onClick={onBack} aria-label="Rudi">
            <Back />
          </button>
        )}
        <p className="muted center pad">Mtumiaji hajapatikana.</p>
      </div>
    );
  }

  const isMe = s.session === user.id;
  const following = s.follows.some((f) => f.from === s.session && f.to === user.id);
  const c = counts(s, user.id);
  const videos = s.videos.filter((v) => v.userId === user.id).sort((a, b) => b.createdAt - a.createdAt);

  return (
    <div className="page">
      {onBack && (
        <button className="icon-btn back" onClick={onBack} aria-label="Rudi">
          <Back />
        </button>
      )}
      <div className="profile-head">
        <Avatar user={user} size={92} />
        <h2>@{user.username}</h2>
        <p className="muted">{user.name}</p>

        <div className="stats">
          <div>
            <strong>{fmt(c.following)}</strong>
            <span>Anafuata</span>
          </div>
          <div>
            <strong>{fmt(c.followers)}</strong>
            <span>Wafuasi</span>
          </div>
          <div>
            <strong>{fmt(c.likes)}</strong>
            <span>Likes</span>
          </div>
        </div>

        {user.bio && <p className="bio">{user.bio}</p>}

        <div className="row center-row">
          {isMe ? (
            <>
              <button className="btn ghost" onClick={() => setEditing(true)}>
                Hariri wasifu
              </button>
              <button className="btn ghost" onClick={actions.logout}>
                Toka
              </button>
            </>
          ) : (
            <button className={`btn ${following ? 'ghost' : 'primary'}`} onClick={() => actions.toggleFollow(user.id)}>
              {following ? 'Unamfuata' : 'Fuata'}
            </button>
          )}
        </div>
      </div>

      <h3 className="section">Video ({videos.length})</h3>
      <VideoGrid
        videos={videos}
        onOpen={onOpenVideos}
        emptyText={isMe ? 'Bado hujapakia video. Bonyeza + kuanza!' : 'Bado hakuna video.'}
      />

      {editing && <EditProfile user={user} onClose={() => setEditing(false)} />}
    </div>
  );
}

// ===================== src/components/Upload.jsx =====================
const MAX_MB = 150;

function Upload({ onDone }) {
  const toast = useToast();
  const fileRef = useRef(null);
  const [file, setFile] = useState(null);
  const [preview, setPreview] = useState(null);
  const [caption, setCaption] = useState('');
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    return () => {
      if (preview) URL.revokeObjectURL(preview);
    };
  }, [preview]);

  function pick(e) {
    const f = e.target.files?.[0];
    e.target.value = '';
    if (!f) return;
    if (!f.type.startsWith('video/')) {
      setError('Chagua faili la video tu.');
      return;
    }
    if (f.size > MAX_MB * 1024 * 1024) {
      setError(`Video ni kubwa mno. Kikomo ni MB ${MAX_MB}.`);
      return;
    }
    setError('');
    setFile(f);
    setPreview(URL.createObjectURL(f));
  }

  async function post() {
    if (!file || busy) return;
    setBusy(true);
    setError('');
    try {
      await actions.addVideo({ file, caption });
      toast('Video imepakiwa! 🎉');
      onDone();
    } catch {
      setError('Imeshindikana kuhifadhi video. Jaribu tena.');
      setBusy(false);
    }
  }

  return (
    <div className="page">
      <h2 className="page-title">Pakia video</h2>

      {preview ? (
        <video className="upload-preview" src={preview} controls playsInline muted loop />
      ) : (
        <button className="dropzone" onClick={() => fileRef.current?.click()}>
          <Film style={{ fontSize: 44 }} />
          <strong>Chagua video</strong>
          <span className="muted small">MP4, MOV au WebM · hadi MB {MAX_MB}</span>
        </button>
      )}
      <input ref={fileRef} type="file" accept="video/*" hidden onChange={pick} />

      {preview && (
        <button className="btn ghost small" onClick={() => fileRef.current?.click()}>
          Badilisha video
        </button>
      )}

      <label htmlFor="cap">Maelezo</label>
      <textarea
        id="cap"
        className="input"
        rows={3}
        maxLength={150}
        value={caption}
        onChange={(e) => setCaption(e.target.value)}
        placeholder="Andika kitu… tumia #hashtag"
      />
      <p className="muted small right">{caption.length}/150</p>

      {error && <p className="error">{error}</p>}

      <button className="btn primary big" disabled={!file || busy} onClick={post}>
        {busy ? 'Inapakia…' : 'Chapisha'}
      </button>
    </div>
  );
}

// ===================== src/App.jsx =====================
function AppInner() {
  const s = useStore();
  const [tab, setTab] = useState('home'); // home | discover | upload | profile
  const [query, setQuery] = useState('');
  const [profileId, setProfileId] = useState(null);
  const [viewer, setViewer] = useState(null); // { videos, index }

  const loggedIn = s.session && s.users.some((u) => u.id === s.session);
  if (!loggedIn) {
    return (
      <div className="app">
        <Auth />
      </div>
    );
  }

  const overlay = !!profileId || !!viewer;

  const openProfile = (id) => {
    setViewer(null);
    if (id === s.session) {
      setProfileId(null);
      setTab('profile');
    } else {
      setProfileId(id);
    }
  };

  const openTag = (tag) => {
    setViewer(null);
    setProfileId(null);
    setQuery('#' + tag);
    setTab('discover');
  };

  const openVideos = (videos, index) => setViewer({ videos, index });

  const NAV = [
    { id: 'home', label: 'Nyumbani', icon: <HomeIcon /> },
    { id: 'discover', label: 'Gundua', icon: <Search /> },
    { id: 'upload', label: 'Pakia', icon: <Plus />, special: true },
    { id: 'profile', label: 'Wasifu', icon: <User /> },
  ];

  return (
    <div className="app">
      {/* Nyumbani inabaki imepakiwa ili nafasi ya kutelezesha isipotee */}
      <div className="screen full" style={tab === 'home' ? undefined : { visibility: 'hidden', pointerEvents: 'none' }}>
        <Home enabled={tab === 'home' && !overlay} onProfile={openProfile} onTag={openTag} />
      </div>

      {tab === 'discover' && (
        <div className="screen">
          <Discover query={query} setQuery={setQuery} onProfile={openProfile} onOpenVideos={openVideos} />
        </div>
      )}
      {tab === 'upload' && (
        <div className="screen">
          <Upload onDone={() => setTab('home')} />
        </div>
      )}
      {tab === 'profile' && (
        <div className="screen">
          <Profile userId={s.session} onOpenVideos={openVideos} />
        </div>
      )}

      <nav className={`nav ${tab === 'home' ? 'clear' : ''}`} aria-label="Menyu kuu">
        {NAV.map((n) => (
          <button
            key={n.id}
            className={`nav-btn ${tab === n.id ? 'on' : ''} ${n.special ? 'special' : ''}`}
            onClick={() => {
              setProfileId(null);
              setViewer(null);
              setTab(n.id);
            }}
            aria-label={n.label}
            aria-current={tab === n.id ? 'page' : undefined}
          >
            <span className="nav-icon">{n.icon}</span>
            {!n.special && <small>{n.label}</small>}
          </button>
        ))}
      </nav>

      {profileId && (
        <div className="overlay">
          <Profile userId={profileId} onBack={() => setProfileId(null)} onOpenVideos={openVideos} />
        </div>
      )}

      {viewer && (
        <div className="overlay viewer">
          <Feed videos={viewer.videos} startIndex={viewer.index} inset={0} onProfile={openProfile} onTag={openTag} />
          <button className="icon-btn floating-back" onClick={() => setViewer(null)} aria-label="Rudi">
            <Back />
          </button>
        </div>
      )}
    </div>
  );
}

// ===================== Kuanzisha =====================
export default function App() {
  return (
    <ToastProvider>
      <style>{CSS}</style>
      <AppInner />
    </ToastProvider>
  );
}
