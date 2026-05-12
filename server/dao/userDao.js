const { getPool } = require('../db');

class UserDao {
  async findByUsername(username) {
    const db = getPool();
    const [rows] = await db.query('SELECT * FROM users WHERE username = ?', [username]);
    return rows[0] || null;
  }

  async create(username, hashedPassword) {
    const db = getPool();
    const [result] = await db.query(
      'INSERT INTO users (username, password) VALUES (?, ?)',
      [username, hashedPassword]
    );
    return { id: result.insertId, username };
  }
}

module.exports = new UserDao();
