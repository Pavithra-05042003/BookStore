document.addEventListener("DOMContentLoaded", function () {
    const component = document.querySelector(".products-component");
    if (!component) {
        console.error("Products component not found");
        return;
    }

    const productContainer = component.querySelector("#productCards");
    const searchInput = component.querySelector("#searchInput");

    if (!productContainer || !searchInput) {
        console.error("Required DOM elements missing");
        return;
    }

    let allProducts = [];

    // Render function
    function renderProducts(products) {
        productContainer.innerHTML = "";

        if (!products || products.length === 0) {
            productContainer.innerHTML = `
                <div class="no-results">
                    No products found
                </div>
            `;
            return;
        }

        products.forEach(product => {
            const card = document.createElement("div");
            card.className = "product-card";
            card.innerHTML = `
                <div class="card-image">
                    <img src="${product.thumbnail}" alt="${product.title}" />
                </div>
                <div class="card-content">
                    <h2 class="product-title">${product.title}</h2>
                    <p class="product-description">${product.description}</p>
                    <h4 class="product-category">${product.category}</h4>
                    <div class="product-footer">
                        <span class="product-price">₹ ${product.price}</span>
                    </div>
                </div>
            `;
            productContainer.appendChild(card);
        });
    }

    // Fetch products
    fetch("/bin/cards")
        .then(res => {
            if (!res.ok) throw new Error("Failed to fetch products");
            return res.json();
        })
        .then(data => {
            console.log("API response:", data);

            // Handle both array and {products:[]} formats
            allProducts = Array.isArray(data) ? data : data.products;
            renderProducts(allProducts);
        })
        .catch(err => {
            console.error("Error:", err);
            productContainer.innerHTML = `
                <div class="error-message">
                    Failed to load products
                </div>
            `;
        });

    // Search functionality
    searchInput.addEventListener("keyup", function () {
        const searchText = this.value.toLowerCase();
        const filtered = allProducts.filter(p =>
            p.title.toLowerCase().includes(searchText) ||
            p.category.toLowerCase().includes(searchText) ||
            p.description.toLowerCase().includes(searchText)
        );
        renderProducts(filtered);
    });
});
