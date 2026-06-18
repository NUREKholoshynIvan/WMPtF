const router = require('express').Router();
const { v4: uuid } = require('uuid');
const { read, write } = require('../db');
const { auth } = require('../middleware');

// Get reviews for a track
router.get('/track/:trackId', (req, res) => {
  const reviews = read('reviews').filter(r => r.trackId === req.params.trackId);
  res.json(reviews);
});

// Add review
router.post('/', auth, (req, res) => {
  const { trackId, text, rating } = req.body;
  if (!trackId || !text || !rating)
    return res.status(400).json({ error: 'Заповніть всі поля' });
  if (rating < 1 || rating > 5)
    return res.status(400).json({ error: 'Рейтинг від 1 до 5' });

  const reviews = read('reviews');
  const existing = reviews.find(r => r.trackId === trackId && r.userId === req.user.id);
  if (existing) return res.status(400).json({ error: 'Ви вже залишили відгук' });

  const review = {
    id: uuid(), trackId,
    userId: req.user.id,
    username: req.user.username,
    text, rating: Number(rating),
    createdAt: new Date().toISOString(),
  };
  reviews.push(review);
  write('reviews', reviews);
  res.json(review);
});

// Delete own review
router.delete('/:id', auth, (req, res) => {
  let reviews = read('reviews');
  const review = reviews.find(r => r.id === req.params.id);
  if (!review) return res.status(404).json({ error: 'Не знайдено' });
  if (review.userId !== req.user.id)
    return res.status(403).json({ error: 'Немає доступу' });
  reviews = reviews.filter(r => r.id !== req.params.id);
  write('reviews', reviews);
  res.json({ ok: true });
});

module.exports = router;
