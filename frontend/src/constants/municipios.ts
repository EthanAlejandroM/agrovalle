/**
 * Municipios del Valle del Cauca.
 *
 * El registro solo deja escoger uno de esta lista, así que usuario.ubicacion_valle siempre
 * queda escrito igual (con tildes y mayúsculas). Por eso el filtro de municipio del catálogo,
 * que compara el nombre exacto, ofrece esta misma lista.
 */
export const MUNICIPIOS_VALLE = [
    "Alcalá", "Andalucía", "Ansermanuevo", "Argelia", "Bolívar", "Buenaventura", "Buga",
    "Bugalagrande", "Caicedonia", "Cali", "Calima", "Candelaria", "Cartago", "Dagua",
    "El Águila", "El Cairo", "El Cerrito", "El Dovio", "Florida", "Ginebra", "Guacarí",
    "Jamundí", "La Cumbre", "La Unión", "La Victoria", "Obando", "Palmira", "Pradera",
    "Restrepo", "Riofrío", "Roldanillo", "San Pedro", "Sevilla", "Toro", "Trujillo", "Tuluá",
    "Ulloa", "Versalles", "Vijes", "Yotoco", "Yumbo", "Zarzal",
] as const;

export type MunicipioValle = (typeof MUNICIPIOS_VALLE)[number];
