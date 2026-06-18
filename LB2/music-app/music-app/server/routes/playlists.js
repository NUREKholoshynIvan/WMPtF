const router = require('express').Router();
const { v4: uuid } = require('uuid');
const { read, write } = require('../db');
const { auth } = require('../middleware');

// Get user playlists
router.get('/', auth, (req, res) => {
  const playlists = read('playlists').filter(p => p.userId === req.user.id);
  res.json(playlists);
});

// Create playlist
router.post('/', auth, (req, res) => {
  const { name } = req.body;
  if (!name) return res.status(400).json({ error: 'Назва обовʼязкова' });
  const playlist = {
    id: uuid(), name,
    userId: req.user.id,
    tracks: [],
    createdAt: new Date().toISOString(),
  };
  const playlists = read('playlists');
  playlists.push(playlist);
  write('playlists', playlists);
  res.json(playlist);
});

// Add track to playlist
router.post('/:id/tracks', auth, (req, res) => {
  const { trackId } = req.body;
  const playlists = read('playlists');
  const pl = playlists.find(p => p.id === req.params.id && p.userId === req.user.id);
  if (!pl) return res.status(404).json({ error: 'Плейлист не знайдено' });
  if (!pl.tracks.includes(trackId)) pl.tracks.push(trackId);
  write('playlists', playlists);
  res.json(pl);
});

// Remove track from playlist
router.delete('/:id/tracks/:trackId', auth, (req, res) => {
  const playlists = read('playlists');
  const pl = playlists.find(p => p.id === req.params.id && p.userId === req.user.id);
  if (!pl) return res.status(404).json({ error: 'Плейлист не знайдено' });
  pl.tracks = pl.tracks.filter(t => t !== req.params.trackId);
  write('playlists', playlists);
  res.json(pl);
});

// Delete playlist
router.delete('/:id', auth, (req, res) => {
  let playlists = read('playlists');
  playlists = playlists.filter(p => !(p.id === req.params.id && p.userId === req.user.id));
  write('playlists', playlists);
  res.json({ ok: true });
});

module.exports = router;
