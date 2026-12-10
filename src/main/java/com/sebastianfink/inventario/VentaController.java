package com.sebastianfink.inventario;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/ventas")
public class VentaController {

    public record Pedido(@NotNull Long productoId, @Positive int cantidad) { }

    private final ProductoRepository productos;
    private final VentaRepository ventas;

    public VentaController(ProductoRepository productos, VentaRepository ventas) {
        this.productos = productos;
        this.ventas = ventas;
    }

    @GetMapping
    public List<Venta> listar() {
        return ventas.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Venta vender(@Valid @RequestBody Pedido pedido) {
        Producto producto = productos.findById(pedido.productoId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
        if (producto.getStock() < pedido.cantidad()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Stock insuficiente");
        }
        producto.setStock(producto.getStock() - pedido.cantidad());
        BigDecimal total = producto.getPrecio().multiply(BigDecimal.valueOf(pedido.cantidad()));
        return ventas.save(new Venta(producto.getId(), pedido.cantidad(), total));
    }
}
