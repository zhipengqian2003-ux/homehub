const { getPool } = require('../db');

class DishDao {
  async findByRestaurantId(restaurantId) {
    const db = getPool();
    const [rows] = await db.query(
      'SELECT * FROM dishes WHERE restaurant_id = ? ORDER BY created_at DESC',
      [restaurantId]
    );
    return rows;
  }

  async findEnabledByUserId(userId) {
    const db = getPool();
    const [rows] = await db.query(
      'SELECT d.*, r.name as restaurant_name FROM dishes d JOIN restaurants r ON d.restaurant_id = r.id WHERE r.user_id = ? AND d.enabled = 1 AND r.enabled = 1',
      [userId]
    );
    return rows;
  }

  async findEnabledByUserAndRestaurant(userId, restaurantId) {
    const db = getPool();
    const [rows] = await db.query(
      'SELECT d.*, r.name as restaurant_name FROM dishes d JOIN restaurants r ON d.restaurant_id = r.id WHERE r.user_id = ? AND d.restaurant_id = ? AND d.enabled = 1 AND r.enabled = 1',
      [userId, restaurantId]
    );
    return rows;
  }

  async findAllByUserId(userId) {
    const db = getPool();
    const [rows] = await db.query(
      'SELECT d.*, r.name as restaurant_name FROM dishes d JOIN restaurants r ON d.restaurant_id = r.id WHERE r.user_id = ?',
      [userId]
    );
    return rows;
  }

  async findAllByUserAndRestaurant(userId, restaurantId) {
    const db = getPool();
    const [rows] = await db.query(
      'SELECT d.*, r.name as restaurant_name FROM dishes d JOIN restaurants r ON d.restaurant_id = r.id WHERE r.user_id = ? AND d.restaurant_id = ?',
      [userId, restaurantId]
    );
    return rows;
  }

  async create(restaurantId, name, price) {
    const db = getPool();
    const [result] = await db.query(
      'INSERT INTO dishes (restaurant_id, name, price) VALUES (?, ?, ?)',
      [restaurantId, name, price]
    );
    return { id: result.insertId, restaurant_id: restaurantId, name, price, enabled: 1 };
  }

  async update(id, name, price) {
    const db = getPool();
    await db.query('UPDATE dishes SET name = ?, price = ? WHERE id = ?', [name, price, id]);
    return { id: Number(id), name, price };
  }

  async toggleEnabled(id, enabled) {
    const db = getPool();
    await db.query('UPDATE dishes SET enabled = ? WHERE id = ?', [enabled ? 1 : 0, id]);
  }

  async delete(id) {
    const db = getPool();
    await db.query('DELETE FROM dishes WHERE id = ?', [id]);
  }
}

module.exports = new DishDao();
