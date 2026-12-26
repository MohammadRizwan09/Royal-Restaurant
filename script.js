
// 1. Order Now Buttons
// Shopping Cart ke through order place hoga.


// 2. Table Booking Form

const bookingForm = document.getElementById("bookingForm");

if (bookingForm) {
    bookingForm.addEventListener("submit", function(event) {
        event.preventDefault();

        const name = document.getElementById("customerName").value;
        const date = document.getElementById("bookingDate").value;
        const guests = document.getElementById("guests").value;

        alert(
            "Thank you " + name +
            "! Your booking request is received.\n" +
            "Date: " + date +
            "\nGuests: " + guests
        );

        bookingForm.reset();
    });
}


// 3. Contact Form

const contactForm = document.getElementById("contactForm");

if (contactForm) {
    contactForm.addEventListener("submit", function(event) {
        event.preventDefault();

        const name = document.getElementById("contactName").value;

        alert("Thank you " + name + "! Your message form was submitted.");

        contactForm.reset();
    });
}


// 4. Shopping Cart

let cart = [];


// 5. Update Cart

function updateCart() {

    const cartItems = document.getElementById("cartItems");
    const cartTotal = document.getElementById("cartTotal");

    if (!cartItems || !cartTotal) return;

    cartItems.innerHTML = "";

    let total = 0;

    if (cart.length === 0) {
        cartItems.textContent = "Your cart is empty.";
    }

    cart.forEach((item, index) => {

        total += item.price * item.quantity;

        const div = document.createElement("div");

        div.innerHTML = `
            <p>
                ${item.name} - ₹${item.price}
                <button onclick="changeQuantity(${index}, -1)">-</button>
                ${item.quantity}
                <button onclick="changeQuantity(${index}, 1)">+</button>
                <button onclick="removeItem(${index})">Remove</button>
            </p>
        `;

        cartItems.appendChild(div);
    });

    cartTotal.textContent = total;
}


// 6. Change Cart Quantity

function changeQuantity(index, change) {

    if (!cart[index]) return;

    cart[index].quantity += change;

    if (cart[index].quantity <= 0) {
        cart.splice(index, 1);
    }

    updateCart();
}


// 7. Remove Cart Item

function removeItem(index) {

    cart.splice(index, 1);

    updateCart();
}


// 8. Load Menu From Backend

async function loadMenu() {

    try {

        const response = await fetch("https://royal-restaurant-backend.onrender.com/api/menu");

        if (!response.ok) {
            throw new Error("Menu loading failed");
        }

        const menuItems = await response.json();

        const foodContainer = document.getElementById("foodContainer");

        if (!foodContainer) return;

        foodContainer.innerHTML = "";

        menuItems.forEach(item => {

            const image = item.image && item.image.trim() !== ""
                ? item.image
               : "images/royal-restaurant-food-background.jpg";

            foodContainer.innerHTML += `
                <div class="food-card">

                    <img src="${image}" alt="${item.name}">

                    <h3>${item.name}</h3>

                    <p>${item.description}</p>

                    <h4>₹${item.price}</h4>

                    <p>${item.category}</p>

                    <button class="add-cart-btn"
                        data-food="${item.name}"
                        data-price="${item.price}">
                        Add to Cart
                    </button>

                    <div class="menu-cart-controls" style="display:none;">

                        <button class="menu-minus">−</button>

                        <span class="menu-quantity">1</span>

                        <button class="menu-plus">+</button>

                    </div>

                </div>
            `;
        });

    } catch (error) {

        console.error("Menu loading error:", error);
        alert("Menu Error: " + error.message);

    }
}

loadMenu();


// 9. Customer Order History

async function loadCustomerOrders() {

    const container = document.getElementById("customerOrders");

    if (!container) return;

    try {

        const response = await fetch(
            "https://royal-restaurant-backend.onrender.com/api/orders/my-orders",
            {
                credentials: "include"
            }
        );

        if (!response.ok) {
            container.textContent = "Please login to view your orders.";
            return;
        }

        const orders = await response.json();

        if (orders.length === 0) {
            container.textContent = "You have not placed any orders yet.";
            return;
        }

        container.innerHTML = "";

        orders.forEach(order => {

            const item = document.createElement("div");

            item.textContent =
                "Order ID: " + order.id +
                " | Food: " + order.foodName +
                " | Quantity: " + order.quantity +
                " | Total: ₹" + order.totalPrice +
                " | Status: " + order.status;

            container.appendChild(item);

        });

    } catch (error) {

        console.error("My Orders error:", error);

        container.textContent = "Orders load nahi hue. Backend check karo.";

    }
}


// 10. Load Customer Orders When Page Opens

loadCustomerOrders();


// 11. Menu Quantity Controls

const foodContainer = document.getElementById("foodContainer");

if (foodContainer) {

    foodContainer.addEventListener("click", function(event) {

        const button = event.target.closest(
            ".add-cart-btn, .menu-plus, .menu-minus"
        );

        if (!button) return;

        const foodCard = button.closest(".food-card");

        const addButton = foodCard.querySelector(".add-cart-btn");
        const controls = foodCard.querySelector(".menu-cart-controls");
        const quantityText = controls.querySelector(".menu-quantity");

        const foodName = addButton.dataset.food;
        const foodPrice = Number(addButton.dataset.price);

        let item = cart.find(food => food.name === foodName);

        if (button.classList.contains("add-cart-btn")) {

            if (!item) {

                cart.push({
                    name: foodName,
                    price: foodPrice,
                    quantity: 1
                });

            }

            addButton.style.display = "none";
            controls.style.display = "flex";

        } else if (button.classList.contains("menu-plus")) {

            if (item) {
                item.quantity++;
            }

        } else if (button.classList.contains("menu-minus")) {

            if (item) {
                item.quantity--;
            }

            if (item && item.quantity <= 0) {

                cart = cart.filter(food => food.name !== foodName);

                controls.style.display = "none";
                addButton.style.display = "inline-block";

            }

        }

        item = cart.find(food => food.name === foodName);

        if (item) {
            quantityText.textContent = item.quantity;
        }

        updateCart();

    });

}


// 12. Checkout - Place Cart Order

const checkoutBtn = document.getElementById("checkoutBtn");

if (checkoutBtn) {

    checkoutBtn.addEventListener("click", async function() {

        if (cart.length === 0) {
            alert("Your cart is empty!");
            return;
        }

        const customerName = document.getElementById("deliveryName").value.trim();
        const customerPhone = document.getElementById("deliveryPhone").value.trim();
        const deliveryAddress = document.getElementById("deliveryAddress").value.trim();
        const deliveryArea = document.getElementById("deliveryArea").value.trim();
        const deliveryCity = document.getElementById("deliveryCity").value.trim();
        const deliveryPincode = document.getElementById("deliveryPincode").value.trim();
        const deliveryLandmark = document.getElementById("deliveryLandmark").value.trim();

        if (!customerName || !customerPhone || !deliveryAddress ||
            !deliveryArea || !deliveryCity || !deliveryPincode) {
            alert("Please fill all required delivery details!");
            return;
        }

        if (!/^[0-9]{10}$/.test(customerPhone)) {
            alert("Please enter a valid 10-digit mobile number!");
            return;
        }

        if (!/^[0-9]{6}$/.test(deliveryPincode)) {
            alert("Please enter a valid 6-digit PIN code!");
            return;
        }

        checkoutBtn.disabled = true;

        try {

            for (const item of cart) {

                const response = await fetch(
                    "https://royal-restaurant-backend.onrender.com/api/orders",
                    {
                        method: "POST",
                        headers: {
                            "Content-Type": "application/json"
                        },
                        credentials: "include",

                        body: JSON.stringify({
                            customerName: customerName,
                            customerPhone: customerPhone,
                            deliveryAddress: deliveryAddress,
                            deliveryArea: deliveryArea,
                            deliveryCity: deliveryCity,
                            deliveryPincode: deliveryPincode,
                            deliveryLandmark: deliveryLandmark,
                            foodName: item.name,
                            quantity: item.quantity,
                            totalPrice: item.price * item.quantity
                        })
                    }
                );

                if (!response.ok) {
                    throw new Error("Order failed: " + response.status);
                }
            }

            alert("Order placed successfully!");

            cart = [];
            updateCart();

            document.querySelectorAll(".food-card").forEach(card => {
                const addButton = card.querySelector(".add-cart-btn");
                const controls = card.querySelector(".menu-cart-controls");
                const quantityText = card.querySelector(".menu-quantity");

                addButton.style.display = "inline-block";
                controls.style.display = "none";
                quantityText.textContent = "1";
            });

            document.getElementById("deliveryName").value = "";
            document.getElementById("deliveryPhone").value = "";
            document.getElementById("deliveryAddress").value = "";
            document.getElementById("deliveryArea").value = "";
            document.getElementById("deliveryCity").value = "";
            document.getElementById("deliveryPincode").value = "";
            document.getElementById("deliveryLandmark").value = "";

            loadCustomerOrders();

        } catch (error) {

            alert("Order place nahi hua. Backend check karo.");
            console.error(error);

        } finally {
            checkoutBtn.disabled = false;
        }

    });
}

// 13. Initial Cart Display

updateCart();


