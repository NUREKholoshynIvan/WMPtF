const jwt = require('jsonwebtoken');
const SECRET = 'music_secret_khnure_pzpi23';

function auth(req, res, next) {
  const header = req.headers.authorization;
  if (!header) return res.status(401).json({ error: 'Не авторизовано' });
  try {
    req.user = jwt.verify(header.split(' ')[1], SECRET);
    next();
  } catch {
    res.status(401).json({ error: 'Невірний токен' });
  }
}

module.exports = { auth, SECRET };
