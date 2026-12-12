package com.AleYLeo.ms_catalogo.config;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.AleYLeo.ms_catalogo.model.Categoria;
import com.AleYLeo.ms_catalogo.model.Producto;
import com.AleYLeo.ms_catalogo.model.ProductoImagen;
import com.AleYLeo.ms_catalogo.repository.CategoriaRepository;
import com.AleYLeo.ms_catalogo.repository.ProductoRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Override
    public void run(String... args) {
        if (categoriaRepository.count() == 0) {
            cargarCatalogoInicial();
        }
    }

    private void cargarCatalogoInicial() {
        Categoria ceramica = categoriaRepository.save(new Categoria(
                "Cerámica",
                "Piezas modeladas a mano en greda tradicional y cerámica gres.",
                "/catalogo/images/jarron_greda_1.webp"
        ));

        Categoria textileria = categoriaRepository.save(new Categoria(
                "Textilería",
                "Tejidos elaborados en lana natural de oveja teñida con raíces y hojas.",
                "/catalogo/images/manta_telar_1.webp"
        ));

        Categoria madera = categoriaRepository.save(new Categoria(
                "Madera",
                "Utensilios y esculturas talladas a mano en maderas recuperadas.",
                "/catalogo/images/bandeja_rauli_1.webp"
        ));

        Categoria mimbre = categoriaRepository.save(new Categoria(
                "Mimbre",
                "Cestería tejida a mano con fibras naturales.",
                "/catalogo/images/canasto_mimbre_1.webp"
        ));

        Categoria joyeria = categoriaRepository.save(new Categoria(
                "Joyería",
                "Piezas de platería trabajadas y pulidas a mano.",
                "/catalogo/images/aretes_plata_1.webp"
        ));

        crearProducto("Jarrón de greda",
                "Modelado a torno y cocido a leña en el secano. Su esmalte mate imita el color de la tierra después de la lluvia.",
                "Greda local, torno y cocción a leña",
                24990, 6, "ALEYLEO-QR-001", ceramica,
                "/catalogo/images/jarron_greda_1.webp",
                "/catalogo/images/jarron_greda_2.webp",
                "/catalogo/images/jarron_greda_3.webp");

        crearProducto("Tazón esmaltado",
                "Tazón de uso diario con esmalte brillante y borde irregular. Ideal para café de olla o té de hierbas.",
                "Greda, esmalte libre de plomo",
                9990, 12, "ALEYLEO-QR-002", ceramica,
                "/catalogo/images/tazon_esmaltado_1.webp",
                "/catalogo/images/tazon_esmaltado_2.webp",
                "/catalogo/images/tazon_esmaltado_3.webp");

        crearProducto("Manta de telar",
                "Tejida a telar de pie con lana de oveja teñida con tintes naturales. Guarda el calor del sur en cada hebra.",
                "Lana de oveja, tintes naturales, telar de pie",
                59990, 3, "ALEYLEO-QR-003", textileria,
                "/catalogo/images/manta_telar_1.webp",
                "/catalogo/images/manta_telar_2.webp",
                "/catalogo/images/manta_telar_3.webp");

        crearProducto("Cojín trenzado",
                "Funda de algodón con trenza tejida a crochet y cierre de madera. Un acento cálido para cualquier rincón.",
                "Algodón, crochet y madera nativa",
                18990, 8, "ALEYLEO-QR-004", textileria,
                "/catalogo/images/cojin_trenzado_1.webp",
                "/catalogo/images/cojin_trenzado_2.webp",
                "/catalogo/images/cojin_trenzado_3.webp");

        crearProducto("Bandeja de raulí",
                "Tallada de una sola pieza de raulí, con vetas visibles y terminación en aceite de linaza.",
                "Raulí nativo, tallado y aceite de linaza",
                32990, 4, "ALEYLEO-QR-005", madera,
                "/catalogo/images/bandeja_rauli_1.webp",
                "/catalogo/images/bandeja_rauli_2.webp",
                "/catalogo/images/bandeja_rauli_3.webp");

        crearProducto("Cuchara tallada",
                "Cuchara de cocina tallada a mano en madera de olivo. Liviana, resistente y única en su veta.",
                "Madera de olivo, tallado manual",
                7990, 15, "ALEYLEO-QR-006", madera,
                "/catalogo/images/cuchara_tallada_1.webp",
                "/catalogo/images/cuchara_tallada_2.webp",
                "/catalogo/images/cuchara_tallada_3.webp");

        crearProducto("Canasto de mimbre",
                "Tejido en mimbre trenzado con asa reforzada. Perfecto para el pan, la feria o como pieza decorativa.",
                "Mimbre trenzado a mano",
                21990, 5, "ALEYLEO-QR-007", mimbre,
                "/catalogo/images/canasto_mimbre_1.webp",
                "/catalogo/images/canasto_mimbre_2.webp",
                "/catalogo/images/canasto_mimbre_3.webp");

        crearProducto("Aretes de plata",
                "Pieza de platería con textura martillada y dije en forma de gota. Cada par se pule a mano.",
                "Plata 950, martillado y pulido manual",
                27990, 2, "ALEYLEO-QR-008", joyeria,
                "/catalogo/images/aretes_plata_1.webp",
                "/catalogo/images/aretes_plata_2.webp",
                "/catalogo/images/aretes_plata_3.webp");
    }

    private void crearProducto(String nombre, String descripcion, String materiales, Integer precio,
                               Integer stock, String codigoQr, Categoria categoria, String... fotos) {
        Producto producto = new Producto();
        producto.setNombre(nombre);
        producto.setDescripcion(descripcion);
        producto.setMaterialesTecnica(materiales);
        producto.setPrecio(precio);
        producto.setStock(stock);
        producto.setCodigoQr(codigoQr);
        producto.setDisponible(stock > 0);
        producto.setCategoria(categoria);
        producto.setImagenUrl(fotos.length > 0 ? fotos[0] : "");

        List<ProductoImagen> imagenes = new ArrayList<>();
        for (int i = 0; i < fotos.length; i++) {
            ProductoImagen imagen = new ProductoImagen(fotos[i], i);
            imagen.setProducto(producto);
            imagenes.add(imagen);
        }
        producto.setImagenes(imagenes);

        productoRepository.save(producto);
    }
}
