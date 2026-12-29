import React from "react";

export function Vehicle({ type }) {
  const bike = type === "BIKE";
  const truck = type === "TRUCK";
  return (
    <svg viewBox="0 0 140 70" aria-hidden="true" className="vehicle">
      <defs>
        <linearGradient id="paint" x2="0" y2="1">
          <stop stopColor="#71b6ff" />
          <stop offset=".57" stopColor="#2476fa" />
          <stop offset=".6" stopColor="#1559da" />
          <stop offset="1" stopColor="#093998" />
        </linearGradient>
        <linearGradient id="glass" x2="0.9" y2=".4">
          <stop stopColor="#8ca5c6" />
          <stop offset="1" stopColor="#192941" />
        </linearGradient>
      </defs>
      <ellipse
        cx="71"
        cy="60"
        rx={bike ? 48 : 62}
        ry="3"
        fill="#11294d"
        opacity=".13"
      />
      {bike ? (
        <g strokeLinejoin="round">
          <path
            d="M39 49L70 41 57 24M72 47H91L102 51M81 14H90L103 49"
            fill="none"
            stroke="#36435a"
            strokeWidth="4"
          />
          <path d="M58 28L89 22 83 47H60L43 31Z" fill="#263348" />
          <path d="M28 19L52 24H67L62 32 40 29Z" fill="#1b2638" />
          <path
            d="M25 19L51 25 65 25Q76 12 88 24L78 34 58 32 34 25Z"
            fill="#ff6934"
          />
          <path d="M69 29L92 23 80 45H66L75 34Z" fill="#f3431a" />
          <path d="M88 14L98 23 92 30 85 23Z" fill="#23354b" />
          <path d="M37 38L62 45 59 50 36 42Z" fill="#8795a9" />
          <path
            d="M94 36Q103 30 114 38"
            fill="none"
            stroke="#ff6232"
            strokeWidth="3"
          />
        </g>
      ) : truck ? (
        <g>
          <rect x="11" y="8" width="77" height="39" rx="3" fill="#bdcadd" />
          <rect x="13" y="10" width="73" height="32" rx="1" fill="#e2e9f2" />
          {[20, 30, 40, 50, 60, 70, 80].map((x) => (
            <path
              key={x}
              d={"M" + x + " 13v26"}
              stroke="#cdd7e4"
              strokeWidth="3"
            />
          ))}
          <path d="M90 19H111L126 37V52H90Z" fill="#f69b22" />
          <path d="M94 23H110L120 36H94Z" fill="url(#glass)" />
          <path d="M9 45H91V49H129V55H9Z" fill="#354761" />
          <rect x="120" y="41" width="6" height="4" fill="white" />
        </g>
      ) : (
        <g>
          <path
            d="M9 43L14 30 35 27Q44 15 59 15H78Q88 15 108 31L125 35Q132 37 132 53L116 55H16L7 51Z"
            fill="url(#paint)"
          />
          <path
            d="M32 30Q45 18 58 18H77Q86 18 101 31Z"
            fill="url(#glass)"
            stroke="#bedaff"
          />
          <path d="M61 18L59 31M40 23L44 30" stroke="#164492" strokeWidth="3" />
          <path d="M9 49L132 49 130 53H12Z" fill="#172f60" />
          <path d="M10 36L24 37 21 41H9Z" fill="#fa5246" />
          <path d="M115 36L129 38 131 42H121Z" fill="white" />
          <path
            d="M61 32V48M92 33L96 43M66 35h7M38 35h7"
            stroke="#134595"
            fill="none"
          />
          <rect x="88" y="28" width="10" height="5" rx="2" fill="#1756c9" />
        </g>
      )}
      {(bike ? [39, 103] : truck ? [26, 48, 108] : [33, 106]).map((x) => (
        <g key={x}>
          <circle
            cx={x}
            cy="50"
            r={bike ? 10 : 8}
            fill={bike ? "none" : "#baccdf"}
            stroke="#172335"
            strokeWidth={bike ? 5 : 6}
          />
          <circle cx={x} cy="50" r="4" fill="#53647e" />
          <circle cx={x} cy="50" r="2" fill="#f5f8ff" />
        </g>
      ))}
    </svg>
  );
}

export function Deck() {
  return (
    <svg viewBox="0 0 240 174" className="deck" aria-hidden="true">
      <defs>
        <pattern id="grid" width="60" height="32" patternUnits="userSpaceOnUse">
          <path
            d="M0 16L30 0 60 16 30 32Z"
            stroke="#fff"
            opacity=".14"
            fill="none"
          />
        </pattern>
        <g id="auto">
          <path d="M0 14L36 34 60 21 25 1Z" fill="#092d89" opacity=".5" />
          <path d="M1 5L21 -6 55 11V19L36 30 1 13Z" fill="#9cbfff" />
          <path d="M1 5L21 -6 55 11 36 22Z" fill="#fff" />
          <path d="M5 5L10 -3 25 -11 39 -4 44 10 30 16Z" fill="#3f68a2" />
          <path d="M10 -3L25 -11 39 -4 24 4Z" fill="#f1f7ff" />
          <path d="M24 4L30 16M16 0L18 12" stroke="white" strokeWidth="2" />
          <path d="M36 22L55 11V19L36 30Z" fill="#d5e5ff" />
          <path d="M39 23L52 16" stroke="#3968af" strokeWidth="3" />
          {[8, 28].map((x) => (
            <ellipse
              key={x}
              cx={x}
              cy={x / 2 + 10}
              rx="3"
              ry="5"
              fill="#102c62"
            />
          ))}
        </g>
      </defs>
      <rect width="240" height="174" fill="url(#grid)" />
      <path d="M9 97L127 40 233 87V98L114 162 9 107Z" fill="#173cb2" />
      <path d="M9 97L127 34 233 87 114 151Z" fill="#5087ff" stroke="#91bcff" />
      <path
        d="M16 96L65 122 170 65 122 40M53 77L98 102M88 58L134 83M93 130L196 75"
        stroke="white"
        strokeOpacity=".85"
        strokeWidth="2"
        fill="none"
      />
      <path
        d="M98 127L120 115M112 115L122 114 120 120"
        fill="none"
        stroke="white"
        strokeWidth="2"
      />
      <use href="#auto" x="93" y="49" />
      <use href="#auto" x="23" y="86" />
      <path d="M184 42V88" stroke="#cbe2ff" strokeWidth="5" />
      <g transform="translate(162 22) skewY(-15)">
        <rect
          width="43"
          height="43"
          rx="7"
          fill="#152fa4"
          stroke="#bddaff"
          strokeWidth="3"
        />
        <text x="10" y="33" fill="white" fontSize="32" fontWeight="800">
          P
        </text>
      </g>
    </svg>
  );
}
