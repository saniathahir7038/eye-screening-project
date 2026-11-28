# Hardware evidence
The original [STL designs, ring distribution and assembly/firmware specification](../../smartkc/hardware/README.md) are already in the repository. [CAD dimensions](cad-dimensions.json) contain extents calculated from those repository STLs with SHA-256 identifiers.

STL files do not encode physical units. Values follow the upstream millimetre design convention and are **CAD extents, not measured dimensions of the printed attachment**. The separately supplied Desktop Prototype Original folder was not present at collection time, so physical identity with those files has not been independently verified.

The upstream design specifies a 12-pixel WS2812/WS2812B LED ring, ATtiny85/Digispark board, USB OTG supply and printed head/base/diffuser. This is a design specification; fitted components and material must still be checked against the actual assembly. Upstream example prices are historical estimates, not current quotations or the user's actual spending. Actual spending is now recorded separately below; the user-supplied component-table screenshot identifies the fitted models below.

[Four real-life prototype photographs](photos/README.md) now document the illuminated ring interior, phone/attachment connection, LED/controller wiring and separate printed components. They do not demonstrate a permanent calibrated camera mount. Next evidence: printing material, ruler/caliper measurements and measured camera/attachment distance if available.

## Reported prototype cost

The user supplied these amounts on 28 November 2026. They document reported spending; receipts were not supplied.

| Item | Cost (INR) |
|---|---:|
| 3D printing, combined printed parts | 4,844 |
| ATtiny85 USB board and OTG cable, combined | 483 |
| Ring LED | 250 |
| Insulated wires | 65 |
| Break wires (user wording) | 12 |
| **Total supplied prototype costs** | **5,654** |

[Cost table](cost-entry.csv) and [structured record](reported-costs.json). Printing and board/OTG amounts remain grouped because individual prices were not supplied. The phone is excluded from this total. The component-table screenshot supplied by the user identifies a **WS2812B 12-bit RGB circular ring (12 LEDs)** and an **ATtiny85 Digispark USB development board**. This records supplied component specifications, not measured electrical characteristics. Physical dimensions and printed material still need confirmation.
