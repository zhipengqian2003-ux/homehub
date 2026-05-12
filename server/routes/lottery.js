const express = require('express');
const router = express.Router();
const lotteryController = require('../controller/lotteryController');

router.get('/restaurant', (req, res) => lotteryController.pickRestaurant(req, res));
router.get('/dish', (req, res) => lotteryController.pickDish(req, res));

module.exports = router;
