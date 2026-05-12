const { getPool } = require('../db');

class RestaurantDao {
  async findAllByUserId(userId) {
    const db = getPool();
    const [rows] = await db.query(
      'SELECT r.*, COUNT(d.id) as dish_count FROM restaurants r LEFT JOIN dishes d ON r.id = d.restaurant_id WHERE r.user_id = ? GROUP BY r.id ORDER BY r.created_at DESC',
      [userId]
    );
    return rows;
  }

  async findEnabledByUserId(userId) {
    const db = getPool();
    const [rows] = await db.query(
      'SELECT * FROM restaurants WHERE user_id = ? AND enabled = 1 ORDER BY created_at DESC',
      [userId]
    );
    return rows;
  }

  async findById(id) {
    const db = getPool();
    const [rows] = await db.query('SELECT * FROM restaurants WHERE id = ?', [id]);
    return rows[0] || null;
  }

  async create(userId, name) {
    const db = getPool();
    const [result] = await db.query(
      'INSERT INTO restaurants (user_id, name) VALUES (?, ?)',
      [userId, name]
    );
    return { id: result.insertId, user_id: userId, name, enabled: 1 };
  }

  async update(id, name) {
    const db = getPool();
    await db.query('UPDATE restaurants SET name = ? WHERE id = ?', [name, id]);
    return { id: Number(id), name };
  }

  async toggleEnabled(id, enabled) {
    const db = getPool();
    await db.query('UPDATE restaurants SET enabled = ? WHERE id = ?', [enabled ? 1 : 0, id]);
  }

  async delete(id) {
    const db = getPool();
    await db.query('DELETE FROM restaurants WHERE id = ?', [id]);
  }
}

module.exports = new RestaurantDao();
