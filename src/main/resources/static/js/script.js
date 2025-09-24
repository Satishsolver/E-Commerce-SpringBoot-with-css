



(() => {
  let productsData = {
    mens: [],
    womens: [],
    electronics: [],
    jewelery: []
  };

  const productsContainer = document.getElementById('product-container');
  const navButtons = document.querySelectorAll('nav button');
  const cartCount = document.getElementById('cart-count');
  const cartModal = document.getElementById('cart-modal');
  const cartList = document.getElementById('cart-list');
  const cartCloseBtn = document.getElementById('cart-close-btn');
  const openCartBtn = document.getElementById('open-cart-btn');
  const cartTotalElem = document.getElementById('cart-total');
  const buyNowCartBtn = document.getElementById('buy-now-cart-btn');
  const searchInput = document.getElementById("search-input");
  const priceFilter = document.getElementById("price-filter");
  const toggleBtn = document.getElementById('theme-toggle');

  let currentCategory = 'mens';
  let cart = {};
  let tempBuyNowItem = null;

  fetch("https://fakestoreapi.com/products")
    .then(response => response.json())
    .then(data => {
      data.forEach(product => {
        const category = product.category.toLowerCase();
        const item = { ...product, name: product.title };
        if (category.includes("men")) productsData.mens.push(item);
        else if (category.includes("women")) productsData.womens.push(item);
        else if (category.includes("electronic")) productsData.electronics.push(item);
        else if (category.includes("jewel")) productsData.jewelery.push(item);
      });

      loadCart();
      updateCartCount();
      renderProducts();
    })
    .catch(error => console.error("Error fetching products:", error));

  function displayProducts(products) {
	if(!productsContainer) return;
    productsContainer.innerHTML = "";

    if (products.length === 0) {
      productsContainer.innerHTML = "<p>No products found.</p>";
      return;
    }

    products.forEach(p => {
      const div = document.createElement("div");
      div.className = 'product';
      div.innerHTML = `
        <img src="${p.image}" alt="${p.name}" loading="lazy" />
        <div class="product-name" title="${p.name}">${p.name}</div>
        <div class="product-price">${formatPrice(p.price)}</div>
        <div class="btn-group">
          <button aria-label="Add ${p.name} to cart" class="add-btn" data-id="${p.id}">Add to Cart</button>
          <button aria-label="Buy ${p.name} now" class="buy-btn" data-id="${p.id}">Buy Now</button>
        </div>
      `;
      productsContainer.appendChild(div);
    });
  }

  function filterAndSearchProducts() {
    let allProducts = productsData[currentCategory] || [];
    const searchText = searchInput.value.toLowerCase();
    const priceValue = priceFilter.value;
    let [minPrice, maxPrice] = priceValue === "all" ? [0, Infinity] : priceValue.split("-").map(Number);

    const filtered = allProducts.filter(p =>
      p.name.toLowerCase().includes(searchText) &&
      p.price >= minPrice &&
      p.price <= maxPrice
    );
    displayProducts(filtered);
  }

  function renderProducts() {
    filterAndSearchProducts();
  }

  function updateCartCount() {
    const count = Object.values(cart).reduce((acc, item) => acc + item.quantity, 0);
    cartCount.textContent = count;
  }

  function saveCart() {
    try {
      sessionStorage.setItem('simple-store-cart', JSON.stringify(cart));
    } catch { }
  }

  function loadCart() {
    try {
      const data = sessionStorage.getItem('simple-store-cart');
      if (data) cart = JSON.parse(data);
    } catch { }
  }

  function addToCart(productId) {
    const product = findProductById(+productId);
    if (!product) return;
    if (cart[productId]) {
      cart[productId].quantity++;
    } else {
      cart[productId] = { product, quantity: 1 };
    }
    updateCartCount();
    saveCart();
    alert(`Added "${product.name}" to cart.`);
  }

  function deleteFromCart(productId) {
    if (cart[productId]) {
      delete cart[productId];
      updateCartCount();
      renderCartItems();
      saveCart();
    }
  }

  function findProductById(id) {
    for (const cat in productsData) {
      const found = productsData[cat].find(p => p.id === id);
      if (found) return found;
    }
    return null;
  }

  function renderCartItems() {
    const source = tempBuyNowItem ? { [tempBuyNowItem.product.id]: tempBuyNowItem } : cart;

    if (Object.keys(source).length === 0) {
      cartList.innerHTML = '<p style="text-align:center; color:#6c757d;">Your cart is empty.</p>';
      cartTotalElem.textContent = 'Total: $0.00';
      return;
    }

    cartList.innerHTML = '';
    let total = 0;
    for (const key in source) {
      const item = source[key];
      const itemTotal = item.product.price * item.quantity;
      total += itemTotal;
      const div = document.createElement('div');
      div.className = 'cart-item';
      div.innerHTML = `
        <img class="cart-item-image" src="${item.product.image}" alt="${item.product.name}" />
        <div class="cart-item-details">
          <div class="cart-item-name">${item.product.name}</div>
          <div class="cart-item-qty-price">Qty: ${item.quantity} × ${formatPrice(item.product.price)} = ${formatPrice(itemTotal)}</div>
        </div>
        ${!tempBuyNowItem ? `<div class="cart-item-actions">
          <button class="cart-btn" aria-label="Remove ${item.product.name} from cart" data-id="${item.product.id}">Remove</button>
        </div>` : ""}
      `;
      cartList.appendChild(div);
    }
    cartTotalElem.textContent = `Total: ${formatPrice(total)}`;
  }

  function buyNow(productId) {
    const product = findProductById(+productId);
    if (!product) return;
    tempBuyNowItem = {
      product,
      quantity: 1
    };
    openCart();
  }

  function buyCart() {
    const source = tempBuyNowItem ? { [tempBuyNowItem.product.id]: tempBuyNowItem } : cart;
    if (Object.keys(source).length === 0) {
      alert('Your cart is empty!');
      return;
    }

    const confirmPurchase = confirm(`Are you sure you want to buy ${Object.keys(source).length} item(s)?`);
    if (!confirmPurchase) return;

    let totalItems = 0;
    let totalPrice = 0;
    for (const key in source) {
      totalItems += source[key].quantity;
      totalPrice += source[key].product.price * source[key].quantity;
    }

    alert(`Thank you for buying ${totalItems} item(s) totaling ${formatPrice(totalPrice)}!`);

    if (tempBuyNowItem) {
      tempBuyNowItem = null;
    } else {
      cart = {};
      saveCart();
    }

    updateCartCount();
    renderCartItems();
    closeCart();
  }

  function openCart() {
    renderCartItems();
    cartModal.classList.add('active');
    cartList.focus();
  }

  function closeCart() {
    tempBuyNowItem = null;
    cartModal.classList.remove('active');
  }

  function formatPrice(price) {
    return '$' + price.toFixed(2);
  }

  navButtons.forEach(btn => {
    btn.addEventListener('click', () => {
      const cat = btn.dataset.cat;
      if (cat === currentCategory) return;
      currentCategory = cat;
      navButtons.forEach(b => b.classList.remove('active'));
      btn.classList.add('active');
      renderProducts();
    });
  });

  searchInput.addEventListener("input", filterAndSearchProducts);
  priceFilter.addEventListener("change", filterAndSearchProducts);

  productsContainer.addEventListener('click', e => {
    if (e.target.classList.contains('add-btn')) {
      const pid = e.target.dataset.id;
      addToCart(pid);
    } else if (e.target.classList.contains('buy-btn')) {
      const pid = e.target.dataset.id;
      buyNow(pid);
    }
  });

  openCartBtn.addEventListener('click', () => {
    tempBuyNowItem = null;
    openCart();
  });
/*  cartCloseBtn.addEventListener('click', closeCart);*/


  cartModal.addEventListener('click', (e) => {
    if (e.target === cartModal) closeCart();
  });

  cartList.addEventListener('click', e => {
    if (e.target.classList.contains('cart-btn')) {
      const pid = e.target.dataset.id;
      deleteFromCart(pid);
    }
  });

  buyNowCartBtn.addEventListener('click', buyCart);

  window.addEventListener('keydown', (e) => {
    if (e.key === 'Escape' && cartModal.classList.contains('active')) {
      closeCart();
    }
  });

  
  if(toggleBtn){
	toggleBtn.addEventListener('click', () => {
	  document.body.classList.toggle('dark-theme');
	  if (document.body.classList.contains('dark-theme')) {
	    toggleBtn.textContent = '☀️ Light Mode';
	    localStorage.setItem('theme', 'dark');
	  } else {
	    toggleBtn.textContent = '🌙 Dark Mode';
	    localStorage.setItem('theme', 'light');
	  }
	});
  }


  if(toggleBtn){
	window.addEventListener('DOMContentLoaded', () => {
	  const savedTheme = localStorage.getItem('theme');
	  if (savedTheme === 'dark') {
	    document.body.classList.add('dark-theme');
	    toggleBtn.textContent = '☀️ Light Mode';
	  }
	});
	
  }

})();
