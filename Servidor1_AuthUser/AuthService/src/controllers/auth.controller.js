const authService = require("../services/auth.service");

async function login(req, res) {
  try {
    const { username, password } = req.body;
    const result = await authService.login(username, password);

    return res.status(200).json({
      message: "Login correcto.",
      user: result
    });
  } catch (error) {
    return res.status(error.status || 500).json({
      message: error.message || "Error al iniciar sesión."
    });
  }
}

module.exports = {
  login
};