const bcrypt = require("bcryptjs");
const jwt = require("jsonwebtoken");
const authRepository = require("../repositories/auth.repository");

async function login(username, password) {
  if (!username || !password) {
    const error = new Error("Usuario y contraseña son obligatorios.");
    error.status = 400;
    throw error;
  }

  if (username.length > 30) {
    const error = new Error("El username no debe exceder 30 caracteres.");
    error.status = 400;
    throw error;
  }

  const user = await authRepository.findUserByUsername(username);

  if (!user) {
    const error = new Error("Usuario o contraseña incorrectos.");
    error.status = 401;
    throw error;
  }

  const active = user.estatus === "1" || user.estatus === true || user.estatus === "1";

  if (!active) {
    const error = new Error("El usuario no está activo.");
    error.status = 403;
    throw error;
  }

  const validPassword = await bcrypt.compare(password, user.password);

  if (!validPassword) {
    const error = new Error("Usuario o contraseña incorrectos.");
    error.status = 401;
    throw error;
  }

  const payload = {
    idUsuario: user.idUsuario,
    idRol: user.idRol,
    rol: user.rol,
    username: user.username,
    idTipoUsuario: user.idTipoUsuario,
    tipoUsuario: user.tipoUsuario
  };

  const token = jwt.sign(payload, process.env.JWT_SECRET || "sicae_secret_key_2026_proyecto_final_seguro", {
    expiresIn: "2h"
  });

  return {
    idUsuario: user.idUsuario,
    idRol: user.idRol,
    rol: user.rol,
    usuario: user.username,
    nombreCompleto: `${user.nombre} ${user.apellidoPaterno} ${user.apellidoMaterno || ""}`.trim(),
    idTipoUsuario: user.idTipoUsuario,
    tipoUsuario: user.tipoUsuario,
    token
  };
}

module.exports = {
  login
};