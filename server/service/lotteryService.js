const restaurantDao = require('../dao/restaurantDao');
const dishDao = require('../dao/dishDao');

class LotteryService {
  async pickRestaurant(userId) {
    const restaurants = await restaurantDao.findEnabledByUserId(userId);
    if (restaurants.length === 0) {
      throw new Error('没有可用的饭店，请先在后台添加并启用');
    }
    return restaurants[Math.floor(Math.random() * restaurants.length)];
  }

  async pickDish(userId, restaurantId) {
    let dishes;
    if (restaurantId) {
      dishes = await dishDao.findEnabledByUserAndRestaurant(userId, restaurantId);
    } else {
      dishes = await dishDao.findEnabledByUserId(userId);
    }
    if (dishes.length === 0) {
      throw new Error('没有可用的菜品，请先在后台添加并启用');
    }
    return dishes[Math.floor(Math.random() * dishes.length)];
  }
}

module.exports = new LotteryService();
