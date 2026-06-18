const router = require('express').Router();
const bcrypt = require('bcryptjs');
const jwt = require('jsonwebtoken');
const { v4: uuid } = require('uuid');
const { read, write } = require('../db');
const { auth, SECRET } = require('../middleware');

// Register
router.post('/register', async (req, res) => {
  const { username, email, password } = req.body;
  if (!username || !email || !password)
    return res.status(400).json({ error: 'Заповніть всі поля' });

  const users = read('users');
  if (users.find(u => u.email === email))
    return res.status(400).json({ error: 'Email вже використовується' });

  const user = {
    id: uuid(), username, email,
    password: await bcrypt.hash(password, 10),
    avatar: '', bio: '', createdAt: new Date().toISOString(),
  };
  users.push(user);
  write('users', users);

  const token = jwt.sign({ id: user.id, username: user.username }, SECRET, { expiresIn: '7d' });
  res.json({ token, user: { id: user.id, username: user.username, email: user.email, bio: user.bio } });
});

// Login
router.post('/login', async (req, res) => {
  const { email, password } = req.body;
  const users = read('users');
  const user = users.find(u => u.email === email);
  if (!user || !(await bcrypt.compare(password, user.password)))
    return res.status(400).json({ error: 'Невірний email або пароль' });

  const token = jwt.sign({ id: user.id, username: user.username }, SECRET, { expiresIn: '7d' });
  res.json({ token, user: { id: user.id, username: user.username, email: user.email, bio: user.bio, avatar: user.avatar } });
});

// Get profile
router.get('/profile', auth, (req, res) => {
  const users = read('users');
  const user = users.find(u => u.id === req.user.id);
  if (!user) return res.status(404).json({ error: 'Не знайдено' });
  const { password, ...safe } = user;
  res.json(safe);
});

// Update profile
router.put('/profile', auth, (req, res) => {
  const { username, bio, avatar } = req.body;
  const users = read('users');
  const idx = users.findIndex(u => u.id === req.user.id);
  if (idx === -1) return res.status(404).json({ error: 'Не знайдено' });
  if (username) users[idx].username = username;
  if (bio !== undefined) users[idx].bio = bio;
  if (avatar !== undefined) users[idx].avatar = avatar;
  write('users', users);
  const { password, ...safe } = users[idx];
  res.json(safe);
});

module.exports = router;
