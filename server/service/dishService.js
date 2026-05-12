const dishDao = require('../dao/dishDao');

class DishService {
  async getByRestaurantId(restaurantId) {
    return await dishDao.findByRestaurantId(restaurantId);
  }

  async getEnabled(userId, restaurantId) {
    if (restaurantId) {
      return await dishDao.findEnabledByUserAndRestaurant(userId, restaurantId);
    }
    return await dishDao.findEnabledByUserId(userId);
  }

  async create(restaurantId, name, price) {
    if (!name || !name.trim()) {
      throw new Error('菜名不能为空');
    }
    if (price === undefined || price === null || price < 0) {
      throw new Error('价格无效');
    }
    return await dishDao.create(restaurantId, name.trim(), Number(price));
  }

  async toggleEnabled(id, enabled) {
    await dishDao.toggleEnabled(id, enabled);
  }

  async delete(id) {
    await dishDao.delete(id);
  }
}

module.exports = new DishService();
