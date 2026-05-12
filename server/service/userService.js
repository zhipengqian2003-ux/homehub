const bcrypt = require('bcryptjs');
const jwt = require('jsonwebtoken');
const config = require('../config');
const userDao = require('../dao/userDao');

class UserService {
  async register(username, password) {
    if (!username || username.trim().length < 2) {
      throw new Error('用户名至少2个字符');
    }
    if (!password || password.length < 6) {
      throw new Error('密码至少6位');
    }

    const existing = await userDao.findByUsername(username.trim());
    if (existing) {
      throw new Error('用户名已存在');
    }

    const hashedPassword = await bcrypt.hash(password, 10);
    const user = await userDao.create(username.trim(), hashedPassword);
    const token = this._generateToken(user.id);
    return { user: { id: user.id, username: user.username }, token };
  }

  async login(username, password) {
    if (!username || !password) {
      throw new Error('请输入用户名和密码');
    }

    const user = await userDao.findByUsername(username.trim());
    if (!user) {
      throw new Error('用户名或密码错误');
    }

    const valid = await bcrypt.compare(password, user.password);
    if (!valid) {
      throw new Error('用户名或密码错误');
    }

    const token = this._generateToken(user.id);
    return { user: { id: user.id, username: user.username }, token };
  }

  _generateToken(userId) {
    return jwt.sign({ userId }, config.jwt.secret, { expiresIn: config.jwt.expiresIn });
  }
}

module.exports = new UserService();
