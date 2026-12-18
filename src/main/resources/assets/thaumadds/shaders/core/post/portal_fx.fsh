#version 150

uniform sampler2D SceneColor;
uniform sampler2D DepthTex;

uniform float GameTime;
uniform float PortalNear;
uniform float PortalFar;
uniform float PortalFadeStart;
uniform float PortalFadeEnd;

in vec2 texCoord;

out vec4 fragColor;

float hash21(vec2 p)
{
    vec3 p3 = fract(vec3(p.xyx) * vec3(0.1031, 0.1030, 0.0973));
    p3 += dot(p3, p3.yzx + 33.33);
    return fract((p3.x + p3.y) * p3.z);
}

float doNoise(vec2 p)
{
    vec2 i = floor(p);
    vec2 f = fract(p);

    f = f * f * (3.0 - 2.0 * f);

    return mix(
        mix(hash21(i), hash21(i + vec2(1.0, 0.0)), f.x),
        mix(hash21(i + vec2(0.0, 1.0)), hash21(i + vec2(1.0, 1.0)), f.x),
        f.y
    );
}

float fbm(vec2 p)
{
    float value = 0.0;
    float amplitude = 0.5;

    mat2 transform = mat2(
         1.6,  1.2,
        -1.2,  1.6
    );

    for(int i = 0; i < 4; i++)
    {
        value += doNoise(p) * amplitude;

        p = transform * p + vec2(17.1, 9.2);
        amplitude *= 0.5;
    }

    return value * (1.0 / 0.9375);
}

void main()
{
    vec2 resolution = vec2(textureSize(SceneColor, 0));
    float aspect = resolution.x / max(resolution.y, 1.0);
    vec2 p = texCoord * vec2(aspect, 1.0);
    float t = GameTime * 250.0;

    vec2 flow = vec2(
        fbm(p * 1.65 + vec2( t, -t * 0.31)),
        fbm(p * 1.65 + vec2(7.2, 19.7) + vec2(-t * 0.43, t * 0.67))
    );

    vec2 domain = p + (flow - 0.5) * 1.7;

    float detail = fbm(domain * 3.1 + vec2(-t * 0.21, t * 0.17));

    float rb = sin(
        dot(domain, vec2(2.7, 3.9))
        + t * 1.4
        + (detail - 0.5) * 4.2
    );

    float fl = clamp(
        detail * 0.78 + (rb * 0.5 + 0.5) * 0.22,
        0.0,
        1.0
    );

    // Depth
    float z = texture(DepthTex, texCoord).r * 2.0 - 1.0;
    float dist = (2.0 * PortalNear * PortalFar) / (PortalFar + PortalNear - z * (PortalFar - PortalNear));

    // Distance-field distortion
    float fr = max(PortalFadeEnd - PortalFadeStart, 0.001);
    float dg = smoothstep(PortalFadeStart - fr * 1.5, PortalFadeStart + fr * 0.45, dist);
    float ra = min(0.6 + fr * 0.25, 3.5);
    float fade = smoothstep(
        PortalFadeStart,
        PortalFadeEnd,
        max(0.0, dist + (fl - 0.5) * 2.0 * ra * dg)
    );

    // Screen-space UV distortion
    float fadeBand = 4.0 * fade * (1.0 - fade);
    vec2 flowDirection = (flow - 0.5) * 2.0;
    flowDirection += vec2(detail - 0.5, 0.5 - detail) * 0.35;
    vec2 uvOffset = vec2(flowDirection.x / aspect, flowDirection.y) * (0.012 * fadeBand);
    vec2 texel = 0.5 / resolution;
    vec2 sampleUV = clamp(texCoord + uvOffset, texel, vec2(1.0) - texel);

    // Chromatic aberration
    vec4 center = texture(SceneColor, sampleUV);
    vec2 chromaDirection = vec2(flowDirection.x / aspect, flowDirection.y);
    chromaDirection /= max(length(chromaDirection), 0.0001);
    vec2 chromaOffset = chromaDirection * (0.002 * fadeBand);
    float red = texture(SceneColor, clamp(sampleUV + chromaOffset, texel, vec2(1.0) - texel)).r;
    float blue = texture(SceneColor, clamp(sampleUV - chromaOffset, texel, vec2(1.0) - texel)).b;

    fragColor = vec4(red, center.g, blue, center.a * (1.0 - fade));
}