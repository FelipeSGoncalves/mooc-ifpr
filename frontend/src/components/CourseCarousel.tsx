"use client";

import { Children, ReactNode, useEffect, useState } from "react";
import { Carousel } from "antd";

const BREAKPOINTS = [
  { query: "(max-width: 576px)", slides: 1 },
  { query: "(max-width: 992px)", slides: 2 },
  { query: "(max-width: 1200px)", slides: 3 },
];
const MAX_SLIDES = 4;

function useVisibleSlides() {
  const [slides, setSlides] = useState(MAX_SLIDES);

  useEffect(() => {
    const lists = BREAKPOINTS.map(({ query }) => window.matchMedia(query));
    const update = () => {
      const index = lists.findIndex((list) => list.matches);
      setSlides(index === -1 ? MAX_SLIDES : BREAKPOINTS[index].slides);
    };

    update();
    lists.forEach((list) => list.addEventListener("change", update));
    return () => lists.forEach((list) => list.removeEventListener("change", update));
  }, []);

  return slides;
}

interface CourseCarouselProps {
  children: ReactNode;
  className?: string;
}

/**
 * Carrossel de cursos. Quando todos cabem na tela, mostra uma linha simples: com menos itens do que
 * `slidesToShow`, o Carousel do antd empurra os cartões para a direita e deixa um espaço vazio à esquerda.
 */
export default function CourseCarousel({ children, className }: CourseCarouselProps) {
  const slides = useVisibleSlides();
  const items = Children.toArray(children);

  if (items.length <= slides) {
    return (
      <div className={className} style={{ display: "flex" }}>
        {items.map((item, index) => (
          <div key={index} style={{ width: `${100 / slides}%` }}>{item}</div>
        ))}
      </div>
    );
  }

  return (
    <Carousel
      key={slides}
      className={className}
      arrows
      dots
      infinite={false}
      speed={500}
      slidesToShow={slides}
      slidesToScroll={slides}
    >
      {items}
    </Carousel>
  );
}
