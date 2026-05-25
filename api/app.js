const express = require('express');
const cors = require('cors');
const db = require('./database');

const app = express();
const PORT = process.env.PORT || 3000;

app.use(cors());
app.use(express.json());

// TEST ENDPOINT
app.get('/', (req, res) => {
    res.json({ message: "Agreee Game API Çalışıyor!" });
});

// KULLANICI KAYDI
app.post('/api/register', (req, res) => {
    const { username, password } = req.body;
    
    if (!username || !password) {
        return res.status(400).json({ error: "Kullanıcı adı ve şifre zorunludur." });
    }

    const sql = `INSERT INTO users (username, password) VALUES (?, ?)`;
    db.run(sql, [username, password], function(err) {
        if (err) {
            console.error("Kayıt hatası:", err.message);
            return res.status(500).json({ error: "Bu kullanıcı adı alınmış olabilir." });
        }
        console.log(`Yeni kayıt: ${username} (ID: ${this.lastID})`);
        res.status(201).json({ id: this.lastID, username });
    });
});

// KULLANICI GİRİŞİ
app.post('/api/login', (req, res) => {
    const { username, password } = req.body;

    const sql = `SELECT id, username FROM users WHERE username = ? AND password = ?`;
    db.get(sql, [username, password], (err, row) => {
        if (err) {
            return res.status(500).json({ error: "Veritabanı hatası." });
        }
        if (row) {
            console.log(`Giriş başarılı: ${username}`);
            res.json(row);
        } else {
            res.status(401).json({ error: "Kullanıcı adı veya şifre hatalı." });
        }
    });
});

// SKOR EKLEME
app.post('/api/scores', (req, res) => {
    const { userId, totalTime, maxLevel, attempts, completed } = req.body;
    
    const isCompleted = completed ? 1 : 0;

    const sql = `INSERT INTO scores (userId, totalTime, maxLevel, attempts, completed) 
                 VALUES (?, ?, ?, ?, ?)`;
                 
    db.run(sql, [userId, totalTime, maxLevel, attempts, isCompleted], function(err) {
        if (err) {
            console.error("Skor ekleme hatası:", err.message);
            return res.status(500).json({ error: "Skor kaydedilemedi." });
        }
        console.log(`Yeni skor: UserID ${userId}, Seviye ${maxLevel}, Süre ${totalTime}s`);
        res.status(201).json({ id: this.lastID });
    });
});

// DÜNYA SIRALAMASINI GETİRME
app.get('/api/scores', (req, res) => {
    const sql = `
        SELECT s.id, s.userId, u.username, s.totalTime, s.maxLevel, s.attempts, s.completed, s.playedAt 
        FROM scores s
        JOIN users u ON s.userId = u.id
        ORDER BY s.completed DESC, s.maxLevel DESC, s.totalTime ASC
        LIMIT 50
    `;
    
    db.all(sql, [], (err, rows) => {
        if (err) {
            console.error("Skorları getirme hatası:", err.message);
            return res.status(500).json({ error: "Skorlar alınamadı." });
        }
        
        // Android tarafındaki boolean dönüşümü için
        const formattedRows = rows.map(row => ({
            ...row,
            completed: row.completed === 1
        }));
        
        res.json(formattedRows);
    });
});

app.listen(PORT, () => {
    console.log(`Sunucu http://localhost:${PORT} adresinde çalışıyor...`);
});
