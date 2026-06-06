document.addEventListener("DOMContentLoaded", function() {
  const carousel = document.querySelector(".carousel");
  const prevBtn = document.querySelector(".carousel-button.prev");
  const nextBtn = document.querySelector(".carousel-button.next");

  const item = carousel.querySelector(".carousel-item");
  const itemWidth = item ? item.offsetWidth + 20 : 300; // width + gap

  prevBtn.addEventListener("click", () => {
    carousel.scrollBy({ left: -itemWidth, behavior: "smooth" });
  });

  nextBtn.addEventListener("click", () => {
    carousel.scrollBy({ left: itemWidth, behavior: "smooth" });
  });

  // Optional auto-scroll every 3 seconds
  setInterval(() => {
    carousel.scrollBy({ left: itemWidth, behavior: "smooth" });
    // Loop back to start if at end
    if (carousel.scrollLeft + carousel.clientWidth >= carousel.scrollWidth) {
      carousel.scrollTo({ left: 0, behavior: "smooth" });
    }
  }, 3000);
});
