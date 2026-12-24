uniform sampler2D DiffuseSampler0;

uniform vec4 ColorModulator;
uniform vec2 BlackHoleCenter;
uniform float BlackHoleSize;

in vec2 texCoord;

out vec4 fragColor;

// Cheap angular noise so the photon ring is not a perfect circle
float hash(float x) {
    return fract(sin(x * 127.1) * 43758.5453);
}

void main() {
    vec2 p = texCoord - BlackHoleCenter;
    float r = length(p);
    float a = atan(p.y, p.x);
    float R = BlackHoleSize;

    // Light bending with chromatic aberration: each color channel bends a little differently
    float pull = (R * R) / (r * r + 0.0001);
    vec3 col;
    col.r = texture(DiffuseSampler0, clamp(BlackHoleCenter + p * (1.0 + 0.62 * pull), 0.0, 1.0)).r;
    col.g = texture(DiffuseSampler0, clamp(BlackHoleCenter + p * (1.0 + 0.60 * pull), 0.0, 1.0)).g;
    col.b = texture(DiffuseSampler0, clamp(BlackHoleCenter + p * (1.0 + 0.58 * pull), 0.0, 1.0)).b;

    // The black sphere
    if (r < R) {
        fragColor = vec4(0.0, 0.0, 0.0, 1.0);
        return;
    }

    // Photon ring: thin, bright, with uneven brightness around it
    float wobble = 0.75 + 0.25 * hash(floor(a * 24.0));
    float ring = exp(-pow((r - R * 1.35) / (R * 0.05), 2.0)) * wobble;
    col += vec3(1.0, 0.95, 0.85) * ring * 2.4;

    // Warm bloom around the disk
    float bloom = exp(-pow((r - R * 2.2) / (R * 1.2), 2.0));
    col += vec3(1.0, 0.55, 0.2) * bloom * 0.7;

    // Soft outer glow fading away from the hole
    col += vec3(0.4, 0.6, 1.0) * exp(-r / (R * 6.0)) * 0.15;

    // Tone map so the bright parts go white instead of clipping
    col = col / (1.0 + col);

    fragColor = vec4(col, 1.0);
}
