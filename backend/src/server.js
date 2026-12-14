require('dotenv').config();
const express = require('express');
const cors = require('cors');
const helmet = require('helmet');
const bcrypt = require('bcryptjs');
const jwt = require('jsonwebtoken');
const pool = require('./db');

const app = express();
app.use(helmet());
app.use(cors());
app.use(express.json({ limit: '1mb' }));
const PORT = Number(process.env.PORT || 3000);
const JWT_SECRET = process.env.JWT_SECRET;

function auth(req, res, next) {
  const header = req.headers.authorization || '';
  const token = header.startsWith('Bearer ') ? header.slice(7) : '';
  if (!token) return res.status(401).json({ success: false, message: 'Please log in again.' });
  try { req.user = jwt.verify(token, JWT_SECRET); next(); }
  catch { return res.status(401).json({ success: false, message: 'Session expired. Please log in again.' }); }
}

app.get('/api/health', async (_req, res) => {
  try { await pool.query('SELECT 1'); res.json({ success: true, message: 'NaviSense API and MySQL are connected.' }); }
  catch (e) { res.status(503).json({ success: false, message: 'MySQL connection failed.', error: e.message }); }
});

// Mirrors the supplied login screen's original first-use auto-registration behavior.
app.post('/api/auth/login-or-register', async (req, res) => {
  try {
    const email = String(req.body.email || '').trim().toLowerCase();
    const password = String(req.body.password || '');
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) return res.status(400).json({ success: false, message: 'Enter a valid email address.' });
    if (password.length < 6) return res.status(400).json({ success: false, message: 'Password must be at least 6 characters.' });
    const [rows] = await pool.execute('SELECT id, email, password_hash FROM users WHERE email = ? LIMIT 1', [email]);
    let user;
    let message;
    if (rows.length) {
      user = rows[0];
      const valid = await bcrypt.compare(password, user.password_hash);
      if (!valid) return res.status(401).json({ success: false, message: 'Incorrect email or password.' });
      message = 'Login successful.';
    } else {
      const hash = await bcrypt.hash(password, 12);
      const [result] = await pool.execute('INSERT INTO users (email, password_hash) VALUES (?, ?)', [email, hash]);
      user = { id: result.insertId, email };
      message = 'Account created successfully.';
    }
    const token = jwt.sign({ userId: user.id, email: user.email }, JWT_SECRET, { expiresIn: '7d' });
    return res.json({ success: true, message, token, user: { id: user.id, email: user.email } });
  } catch (e) { console.error(e); return res.status(500).json({ success: false, message: 'Server error while signing in.' }); }
});

app.get('/api/floors', async (_req, res) => {
  try { const [rows] = await pool.query('SELECT id, name, sort_order FROM floors ORDER BY sort_order'); res.json({ success: true, data: rows }); }
  catch (e) { res.status(500).json({ success: false, message: 'Could not load floors.' }); }
});

app.get('/api/destinations', async (req, res) => {
  try {
    const params = [];
    let sql = 'SELECT d.id, d.name, d.description, f.name AS floor FROM destinations d JOIN floors f ON f.id=d.floor_id';
    if (req.query.floor) { sql += ' WHERE f.name = ?'; params.push(String(req.query.floor)); }
    sql += ' ORDER BY f.sort_order, d.name';
    const [rows] = await pool.execute(sql, params);
    res.json({ success: true, data: rows });
  } catch (e) { res.status(500).json({ success: false, message: 'Could not load destinations.' }); }
});

app.post('/api/history', auth, async (req, res) => {
  const floor = String(req.body.floor || '');
  const destination = String(req.body.destination || '');
  if (!floor || !destination) return res.status(400).json({ success: false, message: 'Floor and destination are required.' });
  const conn = await pool.getConnection();
  try {
    await conn.beginTransaction();
    const [[f]] = await conn.execute('SELECT id FROM floors WHERE name=?', [floor]);
    const [[d]] = await conn.execute('SELECT id FROM destinations WHERE name=? AND floor_id=?', [destination, f?.id || 0]);
    if (!f || !d) { await conn.rollback(); return res.status(404).json({ success: false, message: 'Destination not found for this floor.' }); }
    await conn.execute('INSERT INTO recent_routes (user_id, floor_id, destination_id) VALUES (?, ?, ?)', [req.user.userId, f.id, d.id]);
    await conn.execute('INSERT INTO search_history (user_id, destination_id) VALUES (?, ?)', [req.user.userId, d.id]);
    await conn.commit();
    res.status(201).json({ success: true, message: 'Route saved.' });
  } catch (e) { await conn.rollback(); console.error(e); res.status(500).json({ success: false, message: 'Could not save route.' }); }
  finally { conn.release(); }
});

app.get('/api/history', auth, async (req, res) => {
  try {
    const [rows] = await pool.execute(
      `SELECT rh.id, f.name AS floor, d.name AS destination, rh.created_at
       FROM recent_routes rh JOIN floors f ON f.id=rh.floor_id
       JOIN destinations d ON d.id=rh.destination_id
       WHERE rh.user_id=? ORDER BY rh.created_at DESC LIMIT 20`, [req.user.userId]);
    res.json({ success: true, data: rows });
  } catch (e) { res.status(500).json({ success: false, message: 'Could not load route history.' }); }
});

app.get('/api/help', async (_req, res) => {
  try { const [rows] = await pool.query('SELECT id, title, details, phone FROM help_contacts ORDER BY id'); res.json({ success: true, data: rows }); }
  catch (e) { res.status(500).json({ success: false, message: 'Could not load help contacts.' }); }
});

app.use((err, _req, res, _next) => { console.error(err); res.status(500).json({ success: false, message: 'Unexpected server error.' }); });
app.listen(PORT, '0.0.0.0', () => console.log(`NaviSense API listening on http://localhost:${PORT}`));
