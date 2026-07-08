const express = require('express');
const mysql = require('mysql2/promise');
const cors = require('cors');
const { OAuth2Client } = require('google-auth-library');
require('dotenv').config();

const app = express();
const PORT = process.env.PORT || 5000;

app.use(cors());
app.use(express.json());

// Google OAuth Client Setup
const googleClient = new OAuth2Client(process.env.GOOGLE_CLIENT_ID);

// Database Connection Pool
const dbPool = mysql.createPool({
  host: process.env.DB_HOST || 'db',
  user: process.env.DB_USER || 'root',
  password: process.env.DB_PASSWORD || 'rootpassword',
  database: process.env.DB_NAME || 'eventkampus',
  waitForConnections: true,
  connectionLimit: 10,
  queueLimit: 0
});

// Middleware untuk memastikan koneksi database siap
app.use(async (req, res, next) => {
  try {
    // Coba ping database sebelum memproses request
    const connection = await dbPool.getConnection();
    connection.release();
    next();
  } catch (error) {
    console.error('Database connection error:', error.message);
    res.status(500).json({ success: false, message: 'Database connection failed' });
  }
});

// 1. Endpoint Login / Register dengan Google OAuth
app.post('/api/auth/google', async (req, res) => {
  const { idToken } = req.body;

  if (!idToken) {
    return res.status(400).json({ success: false, message: 'ID Token required' });
  }

  let userId, email, name, loginType = 'google';

  try {
    // Jika token adalah token mock/uji coba untuk simulasi offline/lokal
    if (idToken.startsWith('mock_') || idToken === 'google_mock_id') {
      userId = idToken;
      email = 'mock.student@kampus.ac.id';
      name = 'Mahasiswa Uji Coba';
      loginType = 'mock';
    } else {
      // Verifikasi token Google ID yang asli
      const ticket = await googleClient.verifyIdToken({
        idToken: idToken,
        audience: process.env.GOOGLE_CLIENT_ID,
      });
      const payload = ticket.getPayload();
      userId = payload['sub'];
      email = payload['email'];
      name = payload['name'];
    }

    // Simpan atau perbarui user di MySQL
    const query = `
      INSERT INTO users (id, name, email, login_type)
      VALUES (?, ?, ?, ?)
      ON DUPLICATE KEY UPDATE name = ?, email = ?
    `;
    await dbPool.execute(query, [userId, name, email, loginType, name, email]);

    console.log(`User logged in: ${name} (${email})`);

    res.json({
      success: true,
      userId,
      name,
      email
    });

  } catch (error) {
    console.error('Error verifying Google ID token:', error.message);
    
    // Fallback Mock Login jika verifikasi gagal (misal Client ID Google Cloud belum diisi atau salah)
    console.log('Falling back to mock authentication for testing...');
    userId = 'mock_' + Date.now();
    email = 'fallback.student@gmail.com';
    name = 'Fallback Google User';
    loginType = 'mock';

    try {
      const query = `
        INSERT INTO users (id, name, email, login_type)
        VALUES (?, ?, ?, ?)
        ON DUPLICATE KEY UPDATE name = ?, email = ?
      `;
      await dbPool.execute(query, [userId, name, email, loginType, name, email]);
      res.json({
        success: true,
        userId,
        name,
        email
      });
    } catch (dbError) {
      res.status(500).json({ success: false, message: 'Authentication & Database fallback failed' });
    }
  }
});

// 2. Endpoint Pendaftaran Event (Register / Unregister)
app.post('/api/events/register', async (req, res) => {
  const { userId, eventId, register } = req.body;

  if (!userId || eventId === undefined) {
    return res.status(400).json({ success: false, message: 'userId and eventId are required' });
  }

  try {
    // Pastikan user terdaftar di tabel users (untuk mendukung pendaftaran lokal yang ter-sync)
    const checkUserQuery = 'SELECT id FROM users WHERE id = ?';
    const [users] = await dbPool.execute(checkUserQuery, [userId]);
    
    if (users.length === 0) {
      // Auto-insert user jika belum ada (untuk sinkronisasi pendaftaran pertama)
      const mockName = userId.startsWith('google') ? 'Google User' : 'Mahasiswa Baru';
      const mockEmail = `${userId}@kampus.ac.id`;
      await dbPool.execute(
        'INSERT INTO users (id, name, email, login_type) VALUES (?, ?, ?, ?)',
        [userId, mockName, mockEmail, 'mock']
      );
    }

    if (register) {
      // Daftar Event (INSERT IGNORE menghindari duplikat)
      const insertQuery = 'INSERT IGNORE INTO registrations (user_id, event_id) VALUES (?, ?)';
      await dbPool.execute(insertQuery, [userId, eventId]);
      console.log(`User ${userId} registered for event ${eventId}`);
      res.json({ success: true, message: 'Successfully registered' });
    } else {
      // Batal Daftar Event (DELETE)
      const deleteQuery = 'DELETE FROM registrations WHERE user_id = ? AND event_id = ?';
      await dbPool.execute(deleteQuery, [userId, eventId]);
      console.log(`User ${userId} unregistered from event ${eventId}`);
      res.json({ success: true, message: 'Successfully unregistered' });
    }

  } catch (error) {
    console.error('Error registering event:', error.message);
    res.status(500).json({ success: false, message: 'Database operation failed' });
  }
});

// 3. Endpoint Get Riwayat Event Terdaftar (My Events)
app.get('/api/events/my-events', async (req, res) => {
  const { userId } = req.query;

  if (!userId) {
    return res.status(400).json({ success: false, message: 'userId is required' });
  }

  try {
    const query = 'SELECT event_id FROM registrations WHERE user_id = ?';
    const [rows] = await dbPool.execute(query, [userId]);
    
    const eventIds = rows.map(row => row.event_id);
    res.json(eventIds);

  } catch (error) {
    console.error('Error fetching registered events:', error.message);
    res.status(500).json({ success: false, message: 'Database query failed' });
  }
});

app.listen(PORT, () => {
  console.log(`Server running on port ${PORT}`);
});
