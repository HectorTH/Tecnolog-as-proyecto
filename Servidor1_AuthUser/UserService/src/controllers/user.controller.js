const userService = require("../services/user.service");

async function getProfile(req, res) {
  try {
    const user = await userService.getProfile(req.params.idUsuario);
    return res.status(200).json(user);
  } catch (error) {
    return res.status(error.status || 500).json({
      message: error.message || "Error al consultar perfil."
    });
  }
}

async function registerUser(req, res) {
  try {
    const result = await userService.registerUser(req.body);
    return res.status(201).json(result);
  } catch (error) {
    return res.status(error.status || 500).json({
      message: error.message || "Error al registrar usuario."
    });
  }
}

async function updateUser(req, res) {
  try {
    const result = await userService.updateUser(req.params.idUsuario, req.body);
    return res.status(200).json(result);
  } catch (error) {
    return res.status(error.status || 500).json({
      message: error.message || "Error al actualizar usuario."
    });
  }
}

async function changeStatus(req, res) {
  try {
    const result = await userService.changeStatus(
      req.params.idUsuario,
      req.body.estatus
    );

    return res.status(200).json(result);
  } catch (error) {
    return res.status(error.status || 500).json({
      message: error.message || "Error al cambiar estatus."
    });
  }
}

module.exports = {
  getProfile,
  registerUser,
  updateUser,
  changeStatus
};