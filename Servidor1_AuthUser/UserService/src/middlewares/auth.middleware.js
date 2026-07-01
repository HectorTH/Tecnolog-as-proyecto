const jwt = require("jsonwebtoken");

function verifyToken(req, res, next) {
  const authHeader = req.headers.authorization;

  if (!authHeader) {
    return res.status(401).json({
      message: "Token no proporcionado."
    });
  }

  const parts = authHeader.split(" ");

  if (parts.length !== 2 || parts[0] !== "Bearer") {
    return res.status(401).json({
      message: "Formato de token inválido."
    });
  }

  const token = parts[1];

  try {
    const decoded = jwt.verify(token, process.env.JWT_SECRET || "sicae_secret_key_2026_proyecto_final_seguro");
    req.user = decoded;
    next();
  } catch (error) {
    return res.status(401).json({
      message: "Token inválido o expirado."
    });
  }
}

function requireAdmin(req, res, next) {
  if (!req.user || Number(req.user.idRol) !== 1) {
    return res.status(403).json({
      message: "Solo un administrador puede realizar esta operación."
    });
  }

  next();
}

module.exports = {
  verifyToken,
  requireAdmin
};