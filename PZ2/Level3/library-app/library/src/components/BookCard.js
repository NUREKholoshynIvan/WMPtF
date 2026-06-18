import React from 'react';
import './BookCard.css';

const MARKS = [
  { key: 'favourite', label: '⭐ Вибране' },
  { key: 'read',      label: '✅ Прочитано' },
  { key: 'reading',   label: '📖 Читаю' },
  { key: 'wishlist',  label: '🔖 Бажане' },
];

function BookCard({ book, onDelete, onToggleMark }) {
  return (
    <div className="book-card">
      <div className="book-card__header">
        <div>
          <p className="book-card__title">{book.title}</p>
          <p className="book-card__author">{book.author}</p>
        </div>
        <div className="book-card__right">
          <span className="book-card__genre">{book.genre}</span>
          <button className="book-card__delete" onClick={() => onDelete(book.id)}>✕</button>
        </div>
      </div>

      <div className="book-card__marks">
        {MARKS.map(({ key, label }) => (
          <button
            key={key}
            className={`mark-btn mark-btn--${key} ${book.marks[key] ? 'mark-btn--active' : ''}`}
            onClick={() => onToggleMark(book.id, key)}
          >
            {label}
          </button>
        ))}
      </div>
    </div>
  );
}

export default BookCard;
