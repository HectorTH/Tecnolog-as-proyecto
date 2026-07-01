const pool = require("../config/db");

async function findById(idUsuario) {
  const query = `
    SELECT 
      "idUsuario",
      nombre,
      "apellidoPaterno",
      "apellidoMaterno",
      "claveUsuario",
      email,
      telefono,
      username,
      estatus::text AS estatus,
      "idRol",
      rol,
      "idTipoUsuario",
      "tipoUsuario",
      "idProgramaEducativo",
      "programaEducativo",
      "tiempoCreacion",
      "tempoActualizacion"
    FROM "usuarioFullInfo"
    WHERE "idUsuario" = $1
  `;

  const result = await pool.query(query, [idUsuario]);
  return result.rows[0];
}

async function countByEmailOrUsername(email, username) {
  const query = `
    SELECT COUNT(*)::int AS total
    FROM usuario
    WHERE email = $1 OR username = $2
  `;

  const result = await pool.query(query, [email, username]);
  return result.rows[0].total;
}

async function countByEmailDifferentUser(email, idUsuario) {
  const query = `
    SELECT COUNT(*)::int AS total
    FROM usuario
    WHERE email = $1
    AND "idUsuario" != $2
  `;

  const result = await pool.query(query, [email, idUsuario]);
  return result.rows[0].total;
}

async function insertUser(user) {
  const query = `
    INSERT INTO usuario (
      nombre,
      "apellidoPaterno",
      "apellidoMaterno",
      "claveUsuario",
      email,
      telefono,
      username,
      password,
      estatus,
      "idRol",
      "idTipoUsuario",
      "idProgramaEducativo",
      "tiempoCreacion",
      "tempoActualizacion"
    )
    VALUES (
      $1, $2, $3, $4, $5, $6, $7, $8, B'1',
      $9, $10, $11, CURRENT_TIMESTAMP, NULL
    )
    RETURNING "idUsuario", "claveUsuario"
  `;

  const values = [
    user.nombre,
    user.apellidoPaterno,
    user.apellidoMaterno || null,
    user.claveUsuario,
    user.email,
    user.telefono || null,
    user.username,
    user.password,
    user.idRol,
    user.idTipoUsuario,
    user.idProgramaEducativo
  ];

  const result = await pool.query(query, values);
  return result.rows[0];
}

async function updateUser(idUsuario, user) {
  const query = `
    UPDATE usuario
    SET
      nombre = $1,
      "apellidoPaterno" = $2,
      "apellidoMaterno" = $3,
      email = $4,
      telefono = $5,
      "idRol" = $6,
      "idTipoUsuario" = $7,
      "idProgramaEducativo" = $8,
      "tempoActualizacion" = CURRENT_TIMESTAMP
    WHERE "idUsuario" = $9
  `;

  const values = [
    user.nombre,
    user.apellidoPaterno,
    user.apellidoMaterno || null,
    user.email,
    user.telefono || null,
    user.idRol,
    user.idTipoUsuario,
    user.idProgramaEducativo,
    idUsuario
  ];

  const result = await pool.query(query, values);
  return result.rowCount;
}

async function updateStatus(idUsuario, estatus) {
  const statusValue = estatus ? "1" : "0";

  const query = `
    UPDATE usuario
    SET 
      estatus = $1::bit(1),
      "tempoActualizacion" = CURRENT_TIMESTAMP
    WHERE "idUsuario" = $2
  `;

  const result = await pool.query(query, [statusValue, idUsuario]);
  return result.rowCount;
}

module.exports = {
  findById,
  countByEmailOrUsername,
  countByEmailDifferentUser,
  insertUser,
  updateUser,
  updateStatus
};