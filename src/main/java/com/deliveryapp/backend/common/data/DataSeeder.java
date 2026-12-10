package com.deliveryapp.backend.common.data;

import com.deliveryapp.backend.order.enums.EOrderStatus;
import com.deliveryapp.backend.order.enums.EPaymentType;
import com.deliveryapp.backend.order.model.Order;
import com.deliveryapp.backend.order.model.OrderHistoryItem;
import com.deliveryapp.backend.order.model.OrderItem;
import com.deliveryapp.backend.order.repository.OrderRepository;
import com.deliveryapp.backend.product.enums.EProductStatus;
import com.deliveryapp.backend.product.model.Product;
import com.deliveryapp.backend.product.repository.ProductRepository;
import com.deliveryapp.backend.review.model.Review;
import com.deliveryapp.backend.review.repository.ReviewRepository;
import com.deliveryapp.backend.store.model.Store;
import com.deliveryapp.backend.store.repository.StoreRepository;
import com.deliveryapp.backend.user.enums.ERole;
import com.deliveryapp.backend.user.model.User;
import com.deliveryapp.backend.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import com.deliveryapp.backend.order.service.OrderHistoryService;
import org.springframework.transaction.annotation.Transactional;
import com.deliveryapp.backend.user.model.DeliveryAddress;
import com.deliveryapp.backend.user.repository.DeliveryAddressRepository;
import com.deliveryapp.backend.store.repository.StoreCreationRequestRepository;
import com.deliveryapp.backend.complaint.repository.ComplaintRepository;
import com.deliveryapp.backend.user.repository.EmailVerificationTokenRepository;
import com.deliveryapp.backend.user.repository.PasswordResetTokenRepository;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final StoreRepository storeRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;
    private final OrderRepository orderRepository;
    private final ReviewRepository reviewRepository;
    private final OrderHistoryService orderHistoryService;
    private final DeliveryAddressRepository deliveryAddressRepository;
    private final StoreCreationRequestRepository storeCreationRequestRepository;
    private final ComplaintRepository complaintRepository;
    private final EmailVerificationTokenRepository emailVerificationTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;

    @Transactional
    @Override
    public void run(String... args) throws Exception {

        reviewRepository.deleteAll();
        complaintRepository.deleteAll();
        storeCreationRequestRepository.deleteAll();
        emailVerificationTokenRepository.deleteAll();
        passwordResetTokenRepository.deleteAll();
        deliveryAddressRepository.deleteAll();

        orderRepository.deleteAll();
        productRepository.deleteAll();
        storeRepository.deleteAll();
        userRepository.deleteAll();

        if (userRepository.count() == 0) {

            ////////////// Usuarios
            User lucas = userRepository.save(
                    User.builder()
                            .name("Lucas")
                            .lastName("Darth Vader")
                            .email("lucas@mail.com")
                            .password(passwordEncoder.encode("passDeLucas1"))
                            .role(ERole.ROLE_CONSUMER)
                            .emailVerified(true)
                            .build()
            );

            if (deliveryAddressRepository.countByUserId(lucas.getId()) == 0) {

                deliveryAddressRepository.saveAll(List.of(

                        DeliveryAddress.builder()
                                .address("Av. Colón 2450, Mar del Plata")
                                .latitude(BigDecimal.valueOf(-37.9970000))
                                .longitude(BigDecimal.valueOf(-57.5500000))
                                .isDefault(true)
                                .user(lucas)
                                .build(),

                        DeliveryAddress.builder()
                                .address("Güemes 2700, Mar del Plata")
                                .latitude(BigDecimal.valueOf(-38.0135000))
                                .longitude(BigDecimal.valueOf(-57.5426000))
                                .isDefault(false)
                                .user(lucas)
                                .build()
                ));
            }

            User galo = userRepository.save(
                    User.builder()
                            .name("Galo")
                            .lastName("Skywalker")
                            .email("galo@mail.com")
                            .password(passwordEncoder.encode("passDeGalo1"))
                            .role(ERole.ROLE_MERCHANT)
                            .emailVerified(true)
                            .build()
            );

            User sofia = userRepository.save(
                    User.builder()
                            .name("Sofia")
                            .lastName("Leia")
                            .email("sofia@mail.com")
                            .password(passwordEncoder.encode("passDeSofia1"))
                            .role(ERole.ROLE_MERCHANT)
                            .emailVerified(true)
                            .build()
            );

            User tomas = userRepository.save(
                    User.builder()
                            .name("Tomas")
                            .lastName("Yoda")
                            .email("tomas@mail.com")
                            .password(passwordEncoder.encode("passDeTomas1"))
                            .role(ERole.ROLE_RIDER)
                            .emailVerified(true)
                            .build()
            );

            userRepository.save(
                    User.builder()
                            .name("Nico")
                            .lastName("Chewbacca")
                            .email("nico@mail.com")
                            .password(passwordEncoder.encode("passDeNico1"))
                            .role(ERole.ROLE_ADMINISTRATOR)
                            .emailVerified(true)
                            .build()
            );

            ////////////// Comercios
            Store galoHut = storeRepository.save(
                    Store.builder()
                            .name("Galo Hut")
                            .address("Moreno 2902 - MDP")
                            .owner(galo)
                            .latitude(BigDecimal.valueOf(-37.994044345914496))
                            .longitude(BigDecimal.valueOf(-57.55520222953616))
                            .build()
            );

            Store sushiZen = storeRepository.save(
                    Store.builder()
                            .name("Sushi Zen")
                            .address("Las Heras 2625 - MDP")
                            .owner(sofia)
                            .latitude(BigDecimal.valueOf(-37.994044345914496))
                            .longitude(BigDecimal.valueOf(-57.55520222953616))
                            .build()
            );

            ////////////// Productos de la Pizzería de Galo
            Product pizzaMuzzarella = productRepository.save(
                    Product.builder()
                            .name("Pizza Muzzarella")
                            .price(BigDecimal.valueOf(11000))
                            .description("Clásica salsa de tomate casera, abundante muzzarella derretida y orégano.")
                            .imageURL("/assets/productImgs/1/1.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(8)
                            .store(galoHut)
                            .build()
            );

            Product pizzaNapolitana = productRepository.save(
                    Product.builder()
                            .name("Pizza Napolitana")
                            .price(BigDecimal.valueOf(12500))
                            .description("Salsa de tomate, muzzarella, rodajas de tomate fresco, ajo y albahaca.")
                            .imageURL("/assets/productImgs/1/2.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(5)
                            .store(galoHut)
                            .build()
            );

            productRepository.save(
                    Product.builder()
                            .name("Pizza Fugazzeta")
                            .price(BigDecimal.valueOf(12000))
                            .description("Base crocante con abundante cebolla blanca caramelizada, muzzarella y orégano.")
                            .imageURL("/assets/productImgs/1/3.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(10)
                            .store(galoHut)
                            .build()
            );

            Product pizzaCalabresa = productRepository.save(
                    Product.builder()
                            .name("Pizza Calabresa")
                            .price(BigDecimal.valueOf(13500))
                            .description("Salsa de tomate, muzzarella fundida y rodajas de longaniza calabresa.")
                            .imageURL("/assets/productImgs/1/4.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(3)
                            .store(galoHut)
                            .build()
            );

            Product pizzaJamonMorrones = productRepository.save(
                    Product.builder()
                            .name("Pizza Jamón y Morrones")
                            .price(BigDecimal.valueOf(13200))
                            .description("Salsa de tomate, muzzarella, jamón cocido natural y morrones asados.")
                            .imageURL("/assets/productImgs/1/5.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(7)
                            .store(galoHut)
                            .build()
            );

            productRepository.save(
                    Product.builder()
                            .name("Pizza Cuatro Quesos")
                            .price(BigDecimal.valueOf(14500))
                            .description("Combinación intensa de muzzarella, roquefort, parmesano y queso provolone.")
                            .imageURL("/assets/productImgs/1/6.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(0)
                            .store(galoHut)
                            .build()
            );

            Product pizzaRuculaCrudo = productRepository.save(
                    Product.builder()
                            .name("Pizza Rúcula y Crudo")
                            .price(BigDecimal.valueOf(15200))
                            .description("Muzzarella, jamón crudo estacionado, hojas de rúcula fresca y parmesano.")
                            .imageURL("/assets/productImgs/1/7.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(4)
                            .store(galoHut)
                            .build()
            );

            Product pizzaFugazzetaRellena = productRepository.save(
                    Product.builder()
                            .name("Pizza Fugazzeta Rellena")
                            .price(BigDecimal.valueOf(16000))
                            .description("Doble masa rellena de muzzarella y jamón, cubierta con cebolla dorada.")
                            .imageURL("/assets/productImgs/1/8.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(2)
                            .store(galoHut)
                            .build()
            );

            Product pizzaPepperoni = productRepository.save(
                    Product.builder()
                            .name("Pizza Pepperoni")
                            .price(BigDecimal.valueOf(14000))
                            .description("Salsa de tomate, muzzarella y rodajas de pepperoni ligeramente picante.")
                            .imageURL("/assets/productImgs/1/9.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(9)
                            .store(galoHut)
                            .build()
            );

            productRepository.save(
                    Product.builder()
                            .name("Pizza Provolone")
                            .price(BigDecimal.valueOf(13800))
                            .description("Salsa de tomate, muzzarella y queso provolone gratinado con chimichurri.")
                            .imageURL("/assets/productImgs/1/10.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(6)
                            .store(galoHut)
                            .build()
            );

            productRepository.save(
                    Product.builder()
                            .name("Pizza Anchoas")
                            .price(BigDecimal.valueOf(12800))
                            .description("Salsa de tomate especiada, filetes de anchoas, alcaparras y aceitunas negras.")
                            .imageURL("/assets/productImgs/1/11.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(1)
                            .store(galoHut)
                            .build()
            );

            productRepository.save(
                    Product.builder()
                            .name("Pizza Champiñones")
                            .price(BigDecimal.valueOf(14200))
                            .description("Salsa de tomate, muzzarella, champiñones salteados al ajillo y perejil.")
                            .imageURL("/assets/productImgs/1/12.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(8)
                            .store(galoHut)
                            .build()
            );

            productRepository.save(
                    Product.builder()
                            .name("Pizza Roquefort y Apio")
                            .price(BigDecimal.valueOf(14400))
                            .description("Base de muzzarella con queso azul fundido, apio fresco picado y nueces.")
                            .imageURL("/assets/productImgs/1/13.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(5)
                            .store(galoHut)
                            .build()
            );

            productRepository.save(
                    Product.builder()
                            .name("Pizza Palmitos y Salsa Golf")
                            .price(BigDecimal.valueOf(14800))
                            .description("Muzzarella, jamón cocido, palmitos en rodajas, huevo duro y salsa golf.")
                            .imageURL("/assets/productImgs/1/14.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(3)
                            .store(galoHut)
                            .build()
            );

            productRepository.save(
                    Product.builder()
                            .name("Pizza Vegetariana")
                            .price(BigDecimal.valueOf(13400))
                            .description("Salsa de tomate, muzzarella, berenjenas, zucchini, cebolla y morrones.")
                            .imageURL("/assets/productImgs/1/15.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(7)
                            .store(galoHut)
                            .build()
            );

            ////////////// Productos de Sushi de Sofía
            Product nigiriSalmon = productRepository.save(
                    Product.builder()
                            .name("Nigiri de Salmón")
                            .price(BigDecimal.valueOf(25100))
                            .description("Finas láminas de salmón fresco sobre arroz avinagrado.")
                            .imageURL("/assets/productImgs/2/1.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(10)
                            .store(sushiZen)
                            .build()
            );

            Product rollPhiladelphia = productRepository.save(
                    Product.builder()
                            .name("Roll Philadelphia")
                            .price(BigDecimal.valueOf(23500))
                            .description("Relleno de salmón fresco, queso crema y palta, cubierto con sésamo.")
                            .imageURL("/assets/productImgs/2/2.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(6)
                            .store(sushiZen)
                            .build()
            );

            Product rollNewYork = productRepository.save(
                    Product.builder()
                            .name("Roll New York")
                            .price(BigDecimal.valueOf(22800))
                            .description("Salmón rosado, palta fresca y pepino envueltos en arroz y sésamo.")
                            .imageURL("/assets/productImgs/2/3.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(4)
                            .store(sushiZen)
                            .build()
            );

            Product rollCalifornia = productRepository.save(
                    Product.builder()
                            .name("Roll California")
                            .price(BigDecimal.valueOf(20500))
                            .description("Kanikama, palta y pepino con semillas de sésamo tostado por fuera.")
                            .imageURL("/assets/productImgs/2/4.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(9)
                            .store(sushiZen)
                            .build()
            );

            Product hotRollSalmon = productRepository.save(
                    Product.builder()
                            .name("Hot Roll de Salmón")
                            .price(BigDecimal.valueOf(24900))
                            .description("Roll rebozado en panko crocante, relleno de salmón y queso crema.")
                            .imageURL("/assets/productImgs/2/5.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(2)
                            .store(sushiZen)
                            .build()
            );

            productRepository.save(
                    Product.builder()
                            .name("Sashimi de Salmón")
                            .price(BigDecimal.valueOf(27500))
                            .description("Cortes frescos de salmón rosado premium servidos sin arroz.")
                            .imageURL("/assets/productImgs/2/6.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(0)
                            .store(sushiZen)
                            .build()
            );

            Product rollBuenosAires = productRepository.save(
                    Product.builder()
                            .name("Roll Buenos Aires")
                            .price(BigDecimal.valueOf(26200))
                            .description("Relleno de salmón, langostinos y queso, cubierto con láminas de salmón.")
                            .imageURL("/assets/productImgs/2/7.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(5)
                            .store(sushiZen)
                            .build()
            );

            productRepository.save(
                    Product.builder()
                            .name("Geishas de Salmón")
                            .price(BigDecimal.valueOf(25800))
                            .description("Bocados de queso crema y palta envueltos en láminas de salmón fresco.")
                            .imageURL("/assets/productImgs/2/8.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(7)
                            .store(sushiZen)
                            .build()
            );

            Product rollAcevichado = productRepository.save(
                    Product.builder()
                            .name("Roll Acevichado")
                            .price(BigDecimal.valueOf(26500))
                            .description("Langostinos empanizados y palta, bañado en salsa acevichada cítrica.")
                            .imageURL("/assets/productImgs/2/9.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(3)
                            .store(sushiZen)
                            .build()
            );

            productRepository.save(
                    Product.builder()
                            .name("Temaki de Langostinos")
                            .price(BigDecimal.valueOf(18900))
                            .description("Cono de alga nori relleno de arroz, langostinos furai, palta y queso.")
                            .imageURL("/assets/productImgs/2/10.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(8)
                            .store(sushiZen)
                            .build()
            );

            productRepository.save(
                    Product.builder()
                            .name("Roll Vegano")
                            .price(BigDecimal.valueOf(19500))
                            .description("Palta, pepino, zanahoria glaseada y tomates secos con sésamo.")
                            .imageURL("/assets/productImgs/2/11.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(4)
                            .store(sushiZen)
                            .build()
            );

            Product combinado30 = productRepository.save(
                    Product.builder()
                            .name("Combinado 30 Piezas")
                            .price(BigDecimal.valueOf(48000))
                            .description("Selección variada de rolls, nigiris y geishas de salmón fresco.")
                            .imageURL("/assets/productImgs/2/12.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(1)
                            .store(sushiZen)
                            .build()
            );

            ////////////// Pedidos y Reseñas de Galo Hut
            Order orderGalo1 = orderRepository.save(
                    Order.builder()
                            .consumer(lucas)
                            .rider(tomas)
                            .store(galoHut)
                            .customerAddress("Av. Colón 2450 - MDP")
                            .customerLatitude(BigDecimal.valueOf(-37.9970000))
                            .customerLongitude(BigDecimal.valueOf(-57.5500000))
                            .latitude(galoHut.getLatitude())
                            .longitude(galoHut.getLongitude())
                            .items(List.of(
                                    OrderItem.builder().product(pizzaFugazzetaRellena).quantity(1).unitPrice(pizzaFugazzetaRellena.getPrice()).build(),
                                    OrderItem.builder().product(pizzaMuzzarella).quantity(1).unitPrice(pizzaMuzzarella.getPrice()).build()
                            ))
                            .total(BigDecimal.valueOf(27000))
                            .status(EOrderStatus.COMPLETED)
                            .paymentType(EPaymentType.TRANSFERENCIA)
                            .build()
            );

            reviewRepository.save(
                    Review.builder()
                            .orderId(orderGalo1.getId())
                            .storeId(galoHut.getId())
                            .storeName(galoHut.getName())
                            .consumerId(lucas.getId())
                            .consumerName("Lucas Darth Vader")
                            .rating(5)
                            .comment("¡Espectacular la Fugazzeta Rellena! Llegó súper caliente y con muchísimo queso. Sin dudas vuelvo a pedir.")
                            .items(List.of(
                                    new OrderHistoryItem(pizzaFugazzetaRellena.getId(), pizzaFugazzetaRellena.getName(), pizzaFugazzetaRellena.getPrice(), 1),
                                    new OrderHistoryItem(pizzaMuzzarella.getId(), pizzaMuzzarella.getName(), pizzaMuzzarella.getPrice(), 1)
                            ))
                            .build()
            );

            Order orderGalo2 = orderRepository.save(
                    Order.builder()
                            .consumer(lucas)
                            .rider(tomas)
                            .store(galoHut)
                            .customerAddress("Av. Colón 2450 - MDP")
                            .customerLatitude(BigDecimal.valueOf(-37.9970000))
                            .customerLongitude(BigDecimal.valueOf(-57.5500000))
                            .latitude(galoHut.getLatitude())
                            .longitude(galoHut.getLongitude())
                            .items(List.of(
                                    OrderItem.builder().product(pizzaCalabresa).quantity(1).unitPrice(pizzaCalabresa.getPrice()).build()
                            ))
                            .total(BigDecimal.valueOf(13500))
                            .status(EOrderStatus.COMPLETED)
                            .paymentType(EPaymentType.EFECTIVO)
                            .build()
            );

            reviewRepository.save(
                    Review.builder()
                            .orderId(orderGalo2.getId())
                            .storeId(galoHut.getId())
                            .storeName(galoHut.getName())
                            .consumerId(lucas.getId())
                            .consumerName("Lucas Darth Vader")
                            .rating(4)
                            .comment("Muy buena la masa y el sabor de la Calabresa. Tardó unos minutitos más de lo esperado pero valió la pena.")
                            .items(List.of(
                                    new OrderHistoryItem(pizzaCalabresa.getId(), pizzaCalabresa.getName(), pizzaCalabresa.getPrice(), 1)
                            ))
                            .build()
            );

            Order orderGalo3 = orderRepository.save(
                    Order.builder()
                            .consumer(lucas)
                            .rider(tomas)
                            .store(galoHut)
                            .customerAddress("Av. Colón 2450 - MDP")
                            .customerLatitude(BigDecimal.valueOf(-37.9970000))
                            .customerLongitude(BigDecimal.valueOf(-57.5500000))
                            .latitude(galoHut.getLatitude())
                            .longitude(galoHut.getLongitude())
                            .items(List.of(
                                    OrderItem.builder().product(pizzaNapolitana).quantity(1).unitPrice(pizzaNapolitana.getPrice()).build(),
                                    OrderItem.builder().product(pizzaJamonMorrones).quantity(1).unitPrice(pizzaJamonMorrones.getPrice()).build()
                            ))
                            .total(BigDecimal.valueOf(25700))
                            .status(EOrderStatus.COMPLETED)
                            .paymentType(EPaymentType.TRANSFERENCIA)
                            .build()
            );

            reviewRepository.save(
                    Review.builder()
                            .orderId(orderGalo3.getId())
                            .storeId(galoHut.getId())
                            .storeName(galoHut.getName())
                            .consumerId(lucas.getId())
                            .consumerName("Lucas Darth Vader")
                            .rating(3)
                            .comment("La Napolitana estaba rica, pero llegó un poco tibia y con poco ajo. Zafa, aunque esperaba un poco más.")
                            .items(List.of(
                                    new OrderHistoryItem(pizzaNapolitana.getId(), pizzaNapolitana.getName(), pizzaNapolitana.getPrice(), 1),
                                    new OrderHistoryItem(pizzaJamonMorrones.getId(), pizzaJamonMorrones.getName(), pizzaJamonMorrones.getPrice(), 1)
                            ))
                            .build()
            );

            Order orderGalo4 = orderRepository.save(
                    Order.builder()
                            .consumer(lucas)
                            .rider(tomas)
                            .store(galoHut)
                            .customerAddress("Av. Colón 2450 - MDP")
                            .customerLatitude(BigDecimal.valueOf(-37.9970000))
                            .customerLongitude(BigDecimal.valueOf(-57.5500000))
                            .latitude(galoHut.getLatitude())
                            .longitude(galoHut.getLongitude())
                            .items(List.of(
                                    OrderItem.builder().product(pizzaRuculaCrudo).quantity(1).unitPrice(pizzaRuculaCrudo.getPrice()).build()
                            ))
                            .total(BigDecimal.valueOf(15200))
                            .status(EOrderStatus.COMPLETED)
                            .paymentType(EPaymentType.EFECTIVO)
                            .build()
            );

            reviewRepository.save(
                    Review.builder()
                            .orderId(orderGalo4.getId())
                            .storeId(galoHut.getId())
                            .storeName(galoHut.getName())
                            .consumerId(lucas.getId())
                            .consumerName("Lucas Darth Vader")
                            .rating(2)
                            .comment("Vino bastante cargada de sal y con la masa un poco blanda en el centro. Una lástima.")
                            .items(List.of(
                                    new OrderHistoryItem(pizzaRuculaCrudo.getId(), pizzaRuculaCrudo.getName(), pizzaRuculaCrudo.getPrice(), 1)
                            ))
                            .build()
            );

            // Pedido completado de Galo Hut SIN reseña (para probar el botón "Dejar reseña")
            orderRepository.save(
                    Order.builder()
                            .consumer(lucas)
                            .rider(tomas)
                            .store(galoHut)
                            .customerAddress("Av. Colón 2450 - MDP")
                            .customerLatitude(BigDecimal.valueOf(-37.9970000))
                            .customerLongitude(BigDecimal.valueOf(-57.5500000))
                            .latitude(galoHut.getLatitude())
                            .longitude(galoHut.getLongitude())
                            .items(List.of(
                                    OrderItem.builder().product(pizzaPepperoni).quantity(1).unitPrice(pizzaPepperoni.getPrice()).build()
                            ))
                            .total(pizzaPepperoni.getPrice())
                            .status(EOrderStatus.COMPLETED)
                            .paymentType(EPaymentType.TRANSFERENCIA)
                            .build()
            );

            ////////////// Pedidos y Reseñas de Sushi Zen
            Order orderSushi1 = orderRepository.save(
                    Order.builder()
                            .consumer(lucas)
                            .rider(tomas)
                            .store(sushiZen)
                            .customerAddress("Av. Colón 2450 - MDP")
                            .customerLatitude(BigDecimal.valueOf(-37.9970000))
                            .customerLongitude(BigDecimal.valueOf(-57.5500000))
                            .latitude(sushiZen.getLatitude())
                            .longitude(sushiZen.getLongitude())
                            .items(List.of(
                                    OrderItem.builder().product(combinado30).quantity(1).unitPrice(combinado30.getPrice()).build()
                            ))
                            .total(combinado30.getPrice())
                            .status(EOrderStatus.COMPLETED)
                            .paymentType(EPaymentType.TRANSFERENCIA)
                            .build()
            );

            reviewRepository.save(
                    Review.builder()
                            .orderId(orderSushi1.getId())
                            .storeId(sushiZen.getId())
                            .storeName(sushiZen.getName())
                            .consumerId(lucas.getId())
                            .consumerName("Lucas Darth Vader")
                            .rating(5)
                            .comment("El mejor sushi de Mar del Plata. El Combinado de 30 piezas súper fresco y con excelente presentación.")
                            .items(List.of(
                                    new OrderHistoryItem(combinado30.getId(), combinado30.getName(), combinado30.getPrice(), 1)
                            ))
                            .build()
            );

            Order orderSushi2 = orderRepository.save(
                    Order.builder()
                            .consumer(lucas)
                            .rider(tomas)
                            .store(sushiZen)
                            .customerAddress("Av. Colón 2450 - MDP")
                            .customerLatitude(BigDecimal.valueOf(-37.9970000))
                            .customerLongitude(BigDecimal.valueOf(-57.5500000))
                            .latitude(sushiZen.getLatitude())
                            .longitude(sushiZen.getLongitude())
                            .items(List.of(
                                    OrderItem.builder().product(rollAcevichado).quantity(1).unitPrice(rollAcevichado.getPrice()).build(),
                                    OrderItem.builder().product(nigiriSalmon).quantity(1).unitPrice(nigiriSalmon.getPrice()).build()
                            ))
                            .total(BigDecimal.valueOf(51600))
                            .status(EOrderStatus.COMPLETED)
                            .paymentType(EPaymentType.TRANSFERENCIA)
                            .build()
            );

            reviewRepository.save(
                    Review.builder()
                            .orderId(orderSushi2.getId())
                            .storeId(sushiZen.getId())
                            .storeName(sushiZen.getName())
                            .consumerId(lucas.getId())
                            .consumerName("Lucas Darth Vader")
                            .rating(5)
                            .comment("Increíbles el Roll Acevichado y los Nigiris, se nota que el salmón es del día. Llegó impecable.")
                            .items(List.of(
                                    new OrderHistoryItem(rollAcevichado.getId(), rollAcevichado.getName(), rollAcevichado.getPrice(), 1),
                                    new OrderHistoryItem(nigiriSalmon.getId(), nigiriSalmon.getName(), nigiriSalmon.getPrice(), 1)
                            ))
                            .build()
            );

            Order orderSushi3 = orderRepository.save(
                    Order.builder()
                            .consumer(lucas)
                            .rider(tomas)
                            .store(sushiZen)
                            .customerAddress("Av. Colón 2450 - MDP")
                            .customerLatitude(BigDecimal.valueOf(-37.9970000))
                            .customerLongitude(BigDecimal.valueOf(-57.5500000))
                            .latitude(sushiZen.getLatitude())
                            .longitude(sushiZen.getLongitude())
                            .items(List.of(
                                    OrderItem.builder().product(rollPhiladelphia).quantity(1).unitPrice(rollPhiladelphia.getPrice()).build(),
                                    OrderItem.builder().product(hotRollSalmon).quantity(1).unitPrice(hotRollSalmon.getPrice()).build()
                            ))
                            .total(BigDecimal.valueOf(48400))
                            .status(EOrderStatus.COMPLETED)
                            .paymentType(EPaymentType.EFECTIVO)
                            .build()
            );

            reviewRepository.save(
                    Review.builder()
                            .orderId(orderSushi3.getId())
                            .storeId(sushiZen.getId())
                            .storeName(sushiZen.getName())
                            .consumerId(lucas.getId())
                            .consumerName("Lucas Darth Vader")
                            .rating(3)
                            .comment("El Philadelphia estaba bien, pero el Hot Roll perdió bastante lo crocante en el viaje. Bien de sabor pero mejorable.")
                            .items(List.of(
                                    new OrderHistoryItem(rollPhiladelphia.getId(), rollPhiladelphia.getName(), rollPhiladelphia.getPrice(), 1),
                                    new OrderHistoryItem(hotRollSalmon.getId(), hotRollSalmon.getName(), hotRollSalmon.getPrice(), 1)
                            ))
                            .build()
            );

            Order orderSushi4 = orderRepository.save(
                    Order.builder()
                            .consumer(lucas)
                            .rider(tomas)
                            .store(sushiZen)
                            .customerAddress("Av. Colón 2450 - MDP")
                            .customerLatitude(BigDecimal.valueOf(-37.9970000))
                            .customerLongitude(BigDecimal.valueOf(-57.5500000))
                            .latitude(sushiZen.getLatitude())
                            .longitude(sushiZen.getLongitude())
                            .items(List.of(
                                    OrderItem.builder().product(rollCalifornia).quantity(1).unitPrice(rollCalifornia.getPrice()).build(),
                                    OrderItem.builder().product(rollNewYork).quantity(1).unitPrice(rollNewYork.getPrice()).build()
                            ))
                            .total(BigDecimal.valueOf(43300))
                            .status(EOrderStatus.COMPLETED)
                            .paymentType(EPaymentType.EFECTIVO)
                            .build()
            );

            reviewRepository.save(
                    Review.builder()
                            .orderId(orderSushi4.getId())
                            .storeId(sushiZen.getId())
                            .storeName(sushiZen.getName())
                            .consumerId(lucas.getId())
                            .consumerName("Lucas Darth Vader")
                            .rating(2)
                            .comment("Me pareció un poco chico el tamaño de las piezas para lo que sale, y faltó salsa de soja extra.")
                            .items(List.of(
                                    new OrderHistoryItem(rollCalifornia.getId(), rollCalifornia.getName(), rollCalifornia.getPrice(), 1),
                                    new OrderHistoryItem(rollNewYork.getId(), rollNewYork.getName(), rollNewYork.getPrice(), 1)
                            ))
                            .build()
            );

            // Pedido completado de Sushi Zen SIN reseña (para probar el botón "Dejar reseña")
            orderRepository.save(
                    Order.builder()
                            .consumer(lucas)
                            .rider(tomas)
                            .store(sushiZen)
                            .customerAddress("Av. Colón 2450 - MDP")
                            .customerLatitude(BigDecimal.valueOf(-37.9970000))
                            .customerLongitude(BigDecimal.valueOf(-57.5500000))
                            .latitude(sushiZen.getLatitude())
                            .longitude(sushiZen.getLongitude())
                            .items(List.of(
                                    OrderItem.builder().product(rollBuenosAires).quantity(1).unitPrice(rollBuenosAires.getPrice()).build()
                            ))
                            .total(rollBuenosAires.getPrice())
                            .status(EOrderStatus.COMPLETED)
                            .paymentType(EPaymentType.EFECTIVO)
                            .build()
            );

            List<Order> terminalOrders = orderRepository.findAll()
                    .stream()
                    .filter(order ->
                            order.getStatus() == EOrderStatus.COMPLETED ||
                                    order.getStatus() == EOrderStatus.CANCELLED
                    )
                    .toList();

            for (Order order : terminalOrders) {

                orderHistoryService.archiveOrder(order);

                orderRepository.delete(order);
            }
            System.out.println("Datos de prueba cargados");
        }
    }
}