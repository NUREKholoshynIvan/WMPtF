import React, { useState } from 'react';
import './App.css';
import BookCard from './components/BookCard';
import AddBookForm from './components/AddBookForm';

const INITIAL_BOOKS = [
  { id: 1, title: 'Майстер і Маргарита', author: 'М. Булгаков', genre: 'Роман', marks: { favourite: true, read: false, reading: false, wishlist: false } },
  { id: 2, title: 'Дюна', author: 'Ф. Герберт', genre: 'Фантастика', marks: { favourite: false, read: true, reading: false, wishlist: false } },
  { id: 3, title: 'Кобзар', author: 'Т. Шевченко', genre: 'Поезія', marks: { favourite: true, read: true, reading: false, wishlist: false } },
  { id: 4, title: '1984', author: 'Дж. Оруелл', genre: 'Роман', marks: { favourite: false, read: false, reading: true, wishlist: false } },
];

const FILTERS = [
  { key: 'all',       label: 'Всі' },
  { key: 'favourite', label: '⭐ Вибране' },
  { key: 'read',      label: '✅ Прочитано' },
  { key: 'reading',   label: '📖 Читаю' },
  { key: 'wishlist',  label: '🔖 Бажане' },
];

let nextId = 5;

function App() {
  const [books, setBooks] = useState(INITIAL_BOOKS);
  const [filter, setFilter] = useState('all');

  function addBook({ title, author, genre }) {
    setBooks(prev => [
      ...prev,
      { id: nextId++, title, author, genre, marks: { favourite: false, read: false, reading: false, wishlist: false } }
    ]);
  }

  function deleteBook(id) {
    setBooks(prev => prev.filter(b => b.id !== id));
  }

  function toggleMark(id, mark) {
    setBooks(prev => prev.map(b => {
      if (b.id !== id) return b;
      const newMarks = { ...b.marks, [mark]: !b.marks[mark] };
      if (mark === 'read' && newMarks.read) newMarks.reading = false;
      if (mark === 'reading' && newMarks.reading) newMarks.read = false;
      return { ...b, marks: newMarks };
    }));
  }

  const filtered = filter === 'all' ? books : books.filter(b => b.marks[filter]);

  const stats = {
    total:     books.length,
    read:      books.filter(b => b.marks.read).length,
    favourite: books.filter(b => b.marks.favourite).length,
    wishlist:  books.filter(b => b.marks.wishlist).length,
  };

  return (
    <div className="app">
      <h1>📚 Моя бібліотека</h1>

      <AddBookForm onAdd={addBook} />

      <div className="stats">
        <div className="stat"><span>{stats.total}</span>Всього</div>
        <div className="stat"><span>{stats.read}</span>Прочитано</div>
        <div className="stat"><span>{stats.favourite}</span>Вибране</div>
        <div className="stat"><span>{stats.wishlist}</span>Бажане</div>
      </div>

      <div className="filters">
        {FILTERS.map(f => (
          <button
            key={f.key}
            className={`filter-btn ${filter === f.key ? 'filter-btn--active' : ''}`}
            onClick={() => setFilter(f.key)}
          >
            {f.label}
          </button>
        ))}
      </div>

      {filtered.length === 0 ? (
        <p className="empty">Книг не знайдено</p>
      ) : (
        <div className="books-grid">
          {filtered.map(book => (
            <BookCard
              key={book.id}
              book={book}
              onDelete={deleteBook}
              onToggleMark={toggleMark}
            />
          ))}
        </div>
      )}
    </div>
  );
}

export default App;
