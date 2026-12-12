package com.AleYLeo.ms_catalogo.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import com.AleYLeo.ms_catalogo.model.Categoria;
import com.AleYLeo.ms_catalogo.model.Producto;
import com.AleYLeo.ms_catalogo.repository.CategoriaRepository;
import com.AleYLeo.ms_catalogo.repository.ProductoRepository;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private ProductoService service;

    private Categoria categoria;
    private Producto producto;

    @BeforeEach
    void setUp() {
        categoria = new Categoria("Cerámica", "Greda tradicional", "url");
        categoria.setIdCategoria(1);

        producto = new Producto();
        producto.setIdProducto(1L);
        producto.setNombre("Cántaro de Greda");
        producto.setMaterialesTecnica("Greda bruñida a mano");
        producto.setPrecio(15000);
        producto.setStock(5);
        producto.setCodigoQr("ALEYLEO-QR-001");
        producto.setCategoria(categoria);
    }

    @Test
    void guardar_exito() {
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(categoria));
        when(productoRepository.existsByNombre("Cántaro de Greda")).thenReturn(false);
        when(productoRepository.save(any(Producto.class))).thenReturn(producto);

        String resultado = service.guardar(producto, 1L);

        assertEquals("Producto guardado exitosamente", resultado);
        verify(productoRepository).save(producto);
    }

    @Test
    void descontarStock_exito() {
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(productoRepository.save(any(Producto.class))).thenReturn(producto);

        String resultado = service.descontarStock(1L, 2);

        assertEquals("Stock descontado exitosamente", resultado);
        assertEquals(3, producto.getStock());
    }

    @Test
    void descontarStock_insuficiente() {
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));

        String resultado = service.descontarStock(1L, 10);

        assertTrue(resultado.contains("Stock insuficiente"));
        assertEquals(5, producto.getStock());
    }
}