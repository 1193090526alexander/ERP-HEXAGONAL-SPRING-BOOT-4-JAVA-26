# ¿Por dónde pasan los datos en la capa de dominio? {#flujo-dominio}

Los datos entran como valores sueltos, se vuelven **objetos que se revisan solos** y salen como un `Order` válido más una lista de **eventos** que cuentan lo que pasó.

- Cada dato simple (`Money`, `Quantity`, `SKU`) revisa sus reglas al crearse: si algo está mal, lanza un error y no se crea.[](source:money)
- `OrderItem.from` copia el nombre y el precio del `Product` en ese momento, como una foto.[](source:orderitem)
- `Order.create` revisa los ítems, suma el total y anota el evento `OrderCreated`.[](source:order)
- El dominio no guarda nada en la base de datos: eso lo hace la capa de infraestructura.

@answer scope="Módulo erp-domain · rama 03-ddd · ejemplo con valores inventados"
@meta locale=es
@source order title="Order.java (raíz del agregado)" path=erp-domain/src/main/java/com/develmer/erp_lite/domain/order/Order.java
@source orderitem title="OrderItem.java" path=erp-domain/src/main/java/com/develmer/erp_lite/domain/order/OrderItem.java
@source product title="Product.java" path=erp-domain/src/main/java/com/develmer/erp_lite/domain/product/Product.java
@source money title="Money.java" path=erp-domain/src/main/java/com/develmer/erp_lite/domain/shared/Money.java
@source status title="OrderStatus.java" path=erp-domain/src/main/java/com/develmer/erp_lite/domain/order/OrderStatus.java
@source aggregate title="AggregateRoot.java" path=erp-domain/src/main/java/com/develmer/erp_lite/domain/common/AggregateRoot.java
@source created title="OrderCreated.java" path=erp-domain/src/main/java/com/develmer/erp_lite/domain/order/events/OrderCreated.java

## Explicado para niños: la tienda de juguetes {#para-ninos}

Imagina una tienda de juguetes con una caja registradora muy estricta.

@workflow id=tienda-juguetes title="Comprar un juguete en la tienda"
| role external | Persona |
| role backend | Paso con reglas |
| role messagebus | Aviso |
| nino | Niño con su lista | external |
| juguete | Juguete con etiqueta | backend |
| foto | Foto del precio | backend |
| caja | Caja revisa reglas | backend |
| ticket | Ticket con el total | backend |
| campana | Campana suena | messagebus |
| nino > juguete | elige |
| juguete > foto | copia |
| foto > caja | |
| caja > ticket | todo bien | emphasis |
| ticket > campana | |

@steps id=pasos-ninos
| s1 | Niño con su lista | El niño dice qué quiere y cuántos. Si dice "cero juguetes", la caja no lo acepta. | tienda-juguetes | nino |
| s2 | Juguete con etiqueta | Cada juguete tiene nombre, precio y cuántos quedan en la estantería. En el código es `Product`. | tienda-juguetes | juguete |
| s3 | Foto del precio | La caja toma una foto del nombre y del precio. Si mañana suben el precio, tu compra sigue con el precio de la foto. En el código es `OrderItem`. | tienda-juguetes | foto |
| s4 | Caja revisa reglas | La caja revisa: hay al menos un juguete, ninguno repetido, todos en la misma moneda. Si algo falla, no hay compra. En el código es `Order`. | tienda-juguetes | caja |
| s5 | Ticket con el total | La caja suma los precios y entrega un ticket que dice "pendiente". | tienda-juguetes | ticket |
| s6 | Campana suena | La caja hace sonar una campana para que otros se enteren: "¡hubo una compra!". En el código es el evento `OrderCreated`. | tienda-juguetes | campana |

## ¿Qué piezas tiene el dominio y quién usa a quién? {#piezas}

@architecture id=piezas-dominio title="Paquetes de erp-domain"
| role backend | Agregado o entidad |
| role database | Valor que se revisa solo |
| role messagebus | Evento |
| role security | Base común |
| role external | Quien llama |
| app | Capa de aplicación | external |
| product | Product | backend | source:product |
| order | Order | backend | source:order |
| item | OrderItem | backend | source:orderitem |
| valores | Money, Quantity, SKU | database | source:money |
| estado | OrderStatus | database | source:status |
| eventos | Eventos de dominio | messagebus | source:created |
| base | AggregateRoot | security | source:aggregate |
| app > product | crea |
| app > item | from() |
| app > order | create() |
| item > product | lee precio |
| order > item | contiene |
| order > valores | suma total |
| order > estado | cambia |
| order > eventos | registra | emphasis |
| order > base | hereda | dashed |

| Pieza | Qué guarda | Su regla principal |
| --- | --- | --- |
| `Money` | Cantidad y moneda | No puede ser negativo ni mezclar monedas |
| `Quantity` | Un número entero | Debe ser mayor que 0 |
| `Product` | SKU, nombre, precio, stock | Precio mayor que 0 y stock no negativo |
| `OrderItem` | Copia de nombre y precio, cantidad, subtotal | Solo productos activos |
| `Order` | Cliente, ítems, estado, total | Al menos un ítem y una sola moneda |

## Ejemplo: Ana compra 2 teclados {#ejemplo}

Valores inventados para el ejemplo: un teclado cuesta 50 USD y hay 10 en stock.

@sequence id=crear-orden title="Crear y confirmar una orden"
| actor app | Capa de aplicación | external |
| actor product | Product | backend |
| actor item | OrderItem | backend |
| actor money | Money | database |
| actor order | Order | backend |
| actor eventos | Lista de eventos | messagebus |
| phase | 1. Preparar el producto |
| app | product | Product.create(TEC-001, 50 USD, stock 10) |
| product | app | teclado + ProductCreated | return |
| phase | 2. Crear el ítem |
| app | item | OrderItem.from(teclado, Quantity 2) |
| item | product | ¿activo? ¿precio mayor que 0? |
| item | money | 50 USD × 2 |
| money | item | subtotal 100 USD | return |
| item | app | ítem con foto del precio | return |
| phase | 3. Crear la orden |
| app | order | Order.create(ORD-2026-001, Ana, [ítem]) |
| order | item | validar ítems y moneda |
| order | money | total = 0 + 100 USD |
| order | eventos | registrar OrderCreated | emphasis |
| order | app | orden PENDING, 100 USD | return |
| phase | 4. Confirmar y publicar |
| app | order | confirm() |
| order | eventos | registrar OrderConfirmed | emphasis |
| app | eventos | pullDomainEvents() |
| eventos | app | [OrderCreated, OrderConfirmed] | return |

@steps id=pasos-ejemplo
| e1 | Capa de aplicación | Entra con datos crudos: textos y números. Los convierte en valores como `SKU.of("TEC-001")` y `Money.of(50, USD)`. Un SKU como `"tec1"` falla aquí mismo. | crear-orden | app |
| e2 | OrderItem | `OrderItem.from` rechaza productos inactivos o sin precio. Guarda el nombre "Teclado" y 50 USD como copia, y calcula el subtotal. | crear-orden | item |
| e3 | Money | 50 USD × 2 = 100 USD. Sumar USD con EUR lanzaría un error. | crear-orden | money |
| e4 | Order | `Order.create` genera el `OrderId`, pone el estado PENDING y calcula el total: 0 + 100 = 100 USD. | crear-orden | order |
| e5 | Lista de eventos | Los eventos se acumulan dentro de la orden. La capa de aplicación los saca con `pullDomainEvents()`, que también vacía la lista. | crear-orden | eventos |

```java title="El mismo ejemplo en código"
Product teclado = Product.create(
        SKU.of("TEC-001"), ProductName.of("Teclado"), "Mecánico",
        Money.of(50, Currency.getInstance("USD")), Stock.of(10),
        CategoryReference.of("perifericos"), null, "admin");

OrderItem item = OrderItem.from(teclado, Quantity.of(2));   // subtotal 100 USD

Order orden = Order.create(
        OrderNumber.of("ORD-2026-001"),
        Customer.of(CustomerId.of(1L), "Ana"),
        List.of(item), "ana");                              // PENDING, total 100 USD

orden.confirm();                                            // CONFIRMED
List<DomainEvent> eventos = orden.pullDomainEvents();       // [OrderCreated, OrderConfirmed]
```

@callout level=warning title="Lo que este flujo no hace"
Crear o confirmar la orden no descuenta stock: ni `OrderItem.from` ni `Order.create` revisan si quedan teclados.
Eso debe hacerlo la capa de aplicación, por ejemplo llamando a `teclado.decrementStock(2, "orden ORD-2026-001")` al confirmar.

## ¿Cómo cambia el estado de la orden? {#estados}

@workflow id=estados-orden title="Cambios de estado permitidos"
| role backend | Estado activo |
| role external | Estado final |
| pending | PENDING | backend |
| confirmed | CONFIRMED | backend |
| shipped | SHIPPED | backend |
| delivered | DELIVERED | external |
| cancelled | CANCELLED | external |
| pending > confirmed | confirm() | emphasis |
| pending > cancelled | cancel() | dashed |
| confirmed > shipped | ship() | emphasis |
| confirmed > cancelled | cancel() | dashed |
| shipped > delivered | deliver() | emphasis |

- Cada cambio pasa por `OrderStatus.canTransitionTo`; un salto no permitido, como PENDING a SHIPPED, lanza `IllegalStateException`.[](source:status)
- Solo en PENDING se pueden agregar o quitar ítems con `addItem` y `removeItem`.
- Cada cambio actualiza `auditInfo` y registra su evento: `OrderConfirmed`, `OrderShipped`, `OrderDelivered` u `OrderCancelled`.

## Compruébalo tú mismo {#comprobar}

- [ ] Crea un `Quantity.of(0)` y verifica que lanza `IllegalArgumentException`.
- [ ] Crea una orden con un ítem en USD y otro en EUR, y verifica que `Order.create` falla.
- [ ] Cambia el precio del producto después de crear el `OrderItem` y verifica que el ítem conserva 50 USD.
- [ ] Llama a `ship()` sobre una orden PENDING y verifica que lanza `IllegalStateException`.
- [ ] Llama dos veces a `pullDomainEvents()` y verifica que la segunda devuelve una lista vacía.
