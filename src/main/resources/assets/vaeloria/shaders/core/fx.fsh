#version 150

uniform sampler2D Sampler0;
uniform vec4 ColorModulator;

in vec2 at;
in vec4 tint;
in vec3 kind;

out vec4 fragColor;

void main() {
    vec4 t = texture(Sampler0, at);
    float shape = t.a * tint.a * smoothstep(kind.x - 0.14, kind.x, t.g + 0.001);
    if (shape < 0.003) {
        discard;
    }
    // lõi trắng nóng, rìa ngả màu của hệ
    vec3 color = mix(tint.rgb * t.r, vec3(1.0), kind.z * smoothstep(0.45, 1.0, t.a) * t.r);
    fragColor = vec4(color * shape, shape * kind.y) * ColorModulator;
}
