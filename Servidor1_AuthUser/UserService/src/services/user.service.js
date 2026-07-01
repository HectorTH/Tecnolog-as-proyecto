const bcrypt = require("bcryptjs");
const userRepository = require("../repositories/user.repository");

function validateRequired(value, message) {
  if (value === undefined || value === null || String(value).trim() === "") {
    const error = new Error(message);
    error.status = 400;
    throw error;
  }
}

function validateEmail(email) {
  const regex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

  if (!regex.test(email)) {
    const error = new Error("El formato del correo no es válido.");
    error.status = 400;
    throw error;
  }
}

function generateUserKey(nombre, apellidoPaterno) {
  const n = String(nombre || "U").trim().substring(0, 2).toUpperCase();
  const a = String(apellidoPaterno || "S").trim().substring(0, 2).toUpperCase();
  const number = Math.floor(100 + Math.random() * 900);
  return `${n}${a}-${number}`;
}

function normalizeUserResponse(user) {
  if (!user) {
    return null;
  }

  return {
    ...user,
    estatus: user.estatus === "1" || user.estatus === true
  };
}

async function getProfile(idUsuario) {
  validateRequired(idUsuario, "El idUsuario es obligatorio.");

  const user = await userRepository.findById(idUsuario);

  if (!user) {
    const error = new Error("No existe el usuario solicitado.");
    error.status = 404;
    throw error;
  }

  return normalizeUserResponse(user);
}

async function registerUser(request) {
  validateRegisterRequest(request);

  const repeated = await userRepository.countByEmailOrUsername(
    request.email.trim(),
    request.username.trim()
  );

  if (repeated > 0) {
    const error = new Error("Ya existe un usuario con ese correo o username.");
    error.status = 400;
    throw error;
  }

  const hashedPassword = await bcrypt.hash(request.password, 10);

  const newUser = {
    nombre: request.nombre.trim(),
    apellidoPaterno: request.apellidoPaterno.trim(),
    apellidoMaterno: request.apellidoMaterno ? request.apellidoMaterno.trim() : null,
    claveUsuario: generateUserKey(request.nombre, request.apellidoPaterno),
    email: request.email.trim(),
    telefono: request.telefono ? request.telefono.trim() : null,
    username: request.username.trim(),
    password: hashedPassword,
    idRol: request.idRol,
    idTipoUsuario: request.idTipoUsuario,
    idProgramaEducativo: request.idProgramaEducativo
  };

  const saved = await userRepository.insertUser(newUser);

  return {
    message: "Usuario registrado correctamente.",
    idUsuario: saved.idUsuario,
    claveUsuario: saved.claveUsuario
  };
}

async function updateUser(idUsuario, request) {
  validateRequired(idUsuario, "El idUsuario es obligatorio.");
  validateUpdateRequest(request);

  const exists = await userRepository.findById(idUsuario);

  if (!exists) {
    const error = new Error("No existe el usuario que se desea actualizar.");
    error.status = 404;
    throw error;
  }

  const repeatedEmail = await userRepository.countByEmailDifferentUser(
    request.email.trim(),
    idUsuario
  );

  if (repeatedEmail > 0) {
    const error = new Error("Ya existe otro usuario con ese correo.");
    error.status = 400;
    throw error;
  }

  const rows = await userRepository.updateUser(idUsuario, {
    nombre: request.nombre.trim(),
    apellidoPaterno: request.apellidoPaterno.trim(),
    apellidoMaterno: request.apellidoMaterno ? request.apellidoMaterno.trim() : null,
    email: request.email.trim(),
    telefono: request.telefono ? request.telefono.trim() : null,
    idRol: request.idRol,
    idTipoUsuario: request.idTipoUsuario,
    idProgramaEducativo: request.idProgramaEducativo
  });

  if (rows <= 0) {
    const error = new Error("No se pudo actualizar el usuario.");
    error.status = 500;
    throw error;
  }

  return {
    message: "Usuario actualizado correctamente.",
    idUsuario: Number(idUsuario)
  };
}

async function changeStatus(idUsuario, estatus) {
  validateRequired(idUsuario, "El idUsuario es obligatorio.");

  if (estatus === undefined || estatus === null) {
    const error = new Error("El estatus es obligatorio.");
    error.status = 400;
    throw error;
  }

  const exists = await userRepository.findById(idUsuario);

  if (!exists) {
    const error = new Error("No existe el usuario indicado.");
    error.status = 404;
    throw error;
  }

  const rows = await userRepository.updateStatus(idUsuario, Boolean(estatus));

  if (rows <= 0) {
    const error = new Error("No se pudo cambiar el estatus del usuario.");
    error.status = 500;
    throw error;
  }

  return {
    message: "Estatus del usuario actualizado correctamente.",
    idUsuario: Number(idUsuario),
    estatus: Boolean(estatus)
  };
}

function validateRegisterRequest(request) {
  if (!request) {
    const error = new Error("Los datos del usuario son obligatorios.");
    error.status = 400;
    throw error;
  }

  validateRequired(request.idRol, "El rol es obligatorio.");
  validateRequired(request.idTipoUsuario, "El tipo de usuario es obligatorio.");
  validateRequired(request.idProgramaEducativo, "El programa educativo es obligatorio.");
  validateRequired(request.nombre, "El nombre es obligatorio.");
  validateRequired(request.apellidoPaterno, "El apellido paterno es obligatorio.");
  validateRequired(request.email, "El correo es obligatorio.");
  validateRequired(request.username, "El username es obligatorio.");
  validateRequired(request.password, "La contraseña es obligatoria.");

  validateEmail(request.email);

  if (request.nombre.length > 50) {
    const error = new Error("El nombre no debe exceder 50 caracteres.");
    error.status = 400;
    throw error;
  }

  if (request.apellidoPaterno.length > 50) {
    const error = new Error("El apellido paterno no debe exceder 50 caracteres.");
    error.status = 400;
    throw error;
  }

  if (request.username.length > 30) {
    const error = new Error("El username no debe exceder 30 caracteres.");
    error.status = 400;
    throw error;
  }

  if (request.telefono && request.telefono.length > 10) {
    const error = new Error("El teléfono no debe exceder 10 caracteres.");
    error.status = 400;
    throw error;
  }
}

function validateUpdateRequest(request) {
  if (!request) {
    const error = new Error("Los datos del usuario son obligatorios.");
    error.status = 400;
    throw error;
  }

  validateRequired(request.idRol, "El rol es obligatorio.");
  validateRequired(request.idTipoUsuario, "El tipo de usuario es obligatorio.");
  validateRequired(request.idProgramaEducativo, "El programa educativo es obligatorio.");
  validateRequired(request.nombre, "El nombre es obligatorio.");
  validateRequired(request.apellidoPaterno, "El apellido paterno es obligatorio.");
  validateRequired(request.email, "El correo es obligatorio.");

  validateEmail(request.email);
}

module.exports = {
  getProfile,
  registerUser,
  updateUser,
  changeStatus
};