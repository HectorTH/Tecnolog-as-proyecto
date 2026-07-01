const pool = require("../config/db");

async function findUserByUsername(username) {
  const query = `
    SELECT 
      "idUsuario",
      nombre,
      "apellidoPaterno",
      "apellidoMaterno",
      "claveUsuario",
      email,
      username,
      password,
      estatus,
      "idRol",
      rol,
      "idTipoUsuario",
      "tipoUsuario"
    FROM "usuarioFullInfo"
    WHERE username = $1
  `;

  const result = await pool.query(query, [username]);
  return result.rows[0];
}

module.exports = {
  findUserByUsername
};