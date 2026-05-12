const restaurantDao = require('../dao/restaurantDao');

class RestaurantService {
  async getAll(userId) {
    return await restaurantDao.findAllByUserId(userId);
  }

  async create(userId, name) {
    if (!name || !name.trim()) {
      throw new Error('饭店名称不能为空');
    }
    return await restaurantDao.create(userId, name.trim());
  }

  async update(id, name) {
    if (!name || !name.trim()) {
      throw new Error('饭店名称不能为空');
    }
    return await restaurantDao.update(id, name.trim());
  }

  async toggleEnabled(id, enabled) {
    await restaurantDao.toggleEnabled(id, enabled);
  }

  async delete(id) {
    await restaurantDao.delete(id);
  }
}

module.exports = new RestaurantService();
