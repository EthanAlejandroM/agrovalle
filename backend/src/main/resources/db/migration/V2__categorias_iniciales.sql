-- Las 7 categorías de producto. Los ids son fijos porque el frontend los usa
-- (frontend/src/constants/categorias.ts).
-- ON CONFLICT: en las bases que ya tenían las categorías (local y staging)
-- no inserta nada y no falla.

INSERT INTO public.categoria_producto ("Id_categoria", nombre, descripcion) VALUES
    (1, 'Frutas Frescas', 'Frutas cosechadas listas para consumo o comercialización, incluyendo cítricos, tropicales y de hueso.'),
    (2, 'Verduras y Hortalizas', 'Vegetales frescos, raíces, tubérculos y hortalizas cultivadas para consumo humano.'),
    (3, 'Legumbres y Granos', 'Granos secos, cereales y leguminosas destinados al consumo o procesamiento alimentario.'),
    (4, 'Hierbas y Especias', 'Plantas aromáticas, hojas frescas o secas y condimentos vegetales para cocina o industria.'),
    (5, 'Frutos Secos y Semillas', 'Frutos de cáscara dura y semillas comestibles de alta durabilidad y valor nutricional.'),
    (6, 'Café, Cacao y Té', 'Materias primas y productos derivados artesanales de cultivos agroindustriales de infusión o estimulantes.'),
    (7, 'Alimentos Procesados y Conservas', 'Productos derivados con transformación artesanal o industrial para extender su vida útil.')
ON CONFLICT ("Id_categoria") DO NOTHING;

-- La secuencia sigue después del id más alto, para que una categoría nueva no choque.
SELECT setval('public."categoria_producto_Id_categoria_seq"',
              (SELECT MAX("Id_categoria") FROM public.categoria_producto));
