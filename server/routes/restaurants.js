const express = require('express');
const router = express.Router();
const restaurantController = require('../controller/restaurantController');

router.get('/', (req, res) => restaurantController.getAll(req, res));
router.post('/', (req, res) => restaurantController.create(req, res));
router.put('/:id', (req, res) => restaurantController.update(req, res));
router.put('/:id/toggle', (req, res) => restaurantController.toggleEnabled(req, res));
router.delete('/:id', (req, res) => restaurantController.delete(req, res));

module.exports = router;
