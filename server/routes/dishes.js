const express = require('express');
const router = express.Router();
const dishController = require('../controller/dishController');

router.get('/:restaurantId', (req, res) => dishController.getByRestaurantId(req, res));
router.post('/', (req, res) => dishController.create(req, res));
router.put('/:id', (req, res) => dishController.update(req, res));
router.put('/:id/toggle', (req, res) => dishController.toggleEnabled(req, res));
router.delete('/:id', (req, res) => dishController.delete(req, res));

module.exports = router;
