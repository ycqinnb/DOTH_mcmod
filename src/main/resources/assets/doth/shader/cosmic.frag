#version 120

#define M_PI 3.1415926535897932384626433832795

const int cosmiccount = 10;
const int cosmicoutof = 101;

uniform sampler2D texture0;
uniform vec3 lightlevel;

uniform int time;

uniform float yaw;
uniform float pitch;
uniform float externalScale;

uniform float lightmix;
uniform float opacity;

uniform float starDensity;
uniform float starSize;
uniform float colorShift;
uniform float autoRotate;
uniform float starSharpness;
uniform float starThreshold;
uniform float starGlow;

uniform mat2 cosmicuvs[cosmiccount];

varying vec3 position;

float rand2d(vec2 x) {
    return fract(sin(mod(dot(x, vec2(12.9898, 78.233)), 3.14)) * 43758.5453);
}

mat4 rotationMatrix(vec3 axis, float angle)
{
    axis = normalize(axis);
    float s = sin(angle);
    float c = cos(angle);
    float oc = 1.0 - c;

    return mat4(oc * axis.x * axis.x + c,           oc * axis.x * axis.y - axis.z * s,  oc * axis.z * axis.x + axis.y * s,  0.0,
    oc * axis.x * axis.y + axis.z * s,  oc * axis.y * axis.y + c,           oc * axis.y * axis.z - axis.x * s,  0.0,
    oc * axis.z * axis.x - axis.y * s,  oc * axis.y * axis.z + axis.x * s,  oc * axis.z * axis.z + c,           0.0,
    0.0,                                0.0,                                0.0,                                1.0);
}

void main (void)
{
    vec4 light = gl_Color;
    vec4 mask = texture2D(texture0, gl_TexCoord[0].xy);
    light.rgb *= lightlevel;

    int uvtiles = 16;

    vec4 col = vec4(0.02, 0.04, 0.18, 1.0);

    vec4 dir = normalize(vec4( -position, 0));

    float sb = sin(pitch);
    float cb = cos(pitch);
    dir = normalize(vec4(dir.x, dir.y * cb - dir.z * sb, dir.y * sb + dir.z * cb, 0));

    float sa = sin(-yaw);
    float ca = cos(-yaw);
    dir = normalize(vec4(dir.z * sa + dir.x * ca, dir.y, dir.z * ca - dir.x * sa, 0));

    // 自动旋转
    if (autoRotate > 0.0) {
        float autoYaw = float(time) * 0.01 * autoRotate;
        float sAuto = sin(autoYaw);
        float cAuto = cos(autoYaw);
        dir = normalize(vec4(dir.x * cAuto - dir.z * sAuto, dir.y, dir.x * sAuto + dir.z * cAuto, 0));
    }

    vec4 ray;

    // 所有10个符号都激活，starDensity 控制每颗星的出现概率
    float densityLimit = 10.0;

    for (int i=0; i<16; i++) {
        int mult = 16-i;

        int j = i + 7;
        float rand1 = (j * j * 4321 + j * 8) * 2.0;
        int k = j + 1;
        float rand2 = (k * k * k * 239 + k * 37) * 3.6;
        float rand3 = rand1 * 347.4 + rand2 * 63.4;

        vec3 axis = normalize(vec3(sin(rand1), sin(rand2) , cos(rand3)));
        ray = dir * rotationMatrix(axis, mod(rand3, 2.0*M_PI));

        float rawu = 0.5 + (atan(ray.z,ray.x)/(2.0*M_PI));
        float rawv = 0.5 + (asin(ray.y)/M_PI);

        float scale = float(mult)*0.5 + 2.75;
        float u = rawu * scale * externalScale;
        float v = (rawv + float(time) * 0.0001) * scale * 0.6 * externalScale;

        vec2 tex = vec2( u, v );

        int tu = int(mod(floor(u*float(uvtiles)),float(uvtiles)));
        int tv = int(mod(floor(v*float(uvtiles)),float(uvtiles)));

        int symbol = int(rand2d(vec2(float(tu), float(tv) + float(i) * 10.0)) * float(cosmicoutof));
        int rotation = int(mod(pow(float(tu),float(tv)) + float(tu) + 3.0 + float(tv)*float(i), 8.0));
        bool flip = false;
        if (rotation >= 4) {
            rotation = rotation - 4;
            flip = true;
        }

        // 星星密度控制: 用 float 比较避免 int(float(...)) 构造问题
        if (float(symbol) >= 0.0 && float(symbol) < densityLimit) {

            // starDensity 作为每颗星的出现概率 (默认1.0=全出)
            bool renderStar = true;
            if (starDensity < 1.0) {
                float prob = rand2d(vec2(float(tu)+0.3719, float(tv)+0.8417+float(i)*0.193));
                renderStar = (prob <= starDensity);
            }

            if (renderStar) {

            vec2 cosmictex = vec2(1.0,1.0);
            vec4 tcol = vec4(1.0,0.0,0.0,1.0);

            float ru = clamp(mod(u,1.0)*float(uvtiles) - float(tu), 0.0, 1.0);
            float rv = clamp(mod(v,1.0)*float(uvtiles) - float(tv), 0.0, 1.0);

            if (flip) {
                ru = 1.0 - ru;
            }

            float oru = ru;
            float orv = rv;

            if (rotation == 1) {
                oru = 1.0-rv;
                orv = ru;
            } else if (rotation == 2) {
                oru = 1.0-ru;
                orv = 1.0-rv;
            } else if (rotation == 3) {
                oru = rv;
                orv = 1.0-ru;
            }

            float umin = cosmicuvs[symbol][0][0];
            float umax = cosmicuvs[symbol][1][0];
            float vmin = cosmicuvs[symbol][0][1];
            float vmax = cosmicuvs[symbol][1][1];

            cosmictex.x = umin * (1.0-oru) + umax * oru;
            cosmictex.y = vmin * (1.0-orv) + vmax * orv;

            tcol = texture2D(texture0, cosmictex);

            // 星星大小: 缩小 smoothstep 范围
            float blendS = 0.15 / starSize;
            float blendE = 0.48 / starSize;
            // starThreshold 硬裁掉暗部, starSharpness 压曲线
            float starR = max(tcol.r - starThreshold, 0.0) / max(1.0 - starThreshold, 0.001);
            starR = pow(starR, starSharpness);
            // starSize 只控制空间范围(smoothstep)
            float layerBlend = (0.5 + 1.0/float(mult))
                             * (1.0-smoothstep(blendS, blendE, abs(rawv-0.5)));
            // starGlow: 0=亮度控透明度(星场模式), 1=透明度独立 保留渐变光晕
            float a = (starGlow > 0.5) ? layerBlend : starR * layerBlend;

            // 五彩斑斓
            if (colorShift > 0.01) {
                float starRand = fract(rand1 * 789.123 + rand2 * 456.789 + float(tu) * 0.123 + float(tv) * 0.456);
                float thisShift = colorShift * (0.3 + 0.7 * starRand);
                if (thisShift > 0.02) {
                    float hueSpeed = 0.05 + colorShift * 0.55;
                    float hue = float(time) * hueSpeed + starRand * 6.283;
                    vec3 rainbowCol = vec3(
                        sin(hue) * 0.5 + 0.5,
                        sin(hue + 2.094) * 0.5 + 0.5,
                        sin(hue + 4.188) * 0.5 + 0.5
                    );
                    tcol.rgb = mix(tcol.rgb, rainbowCol * (tcol.r + 0.4), thisShift);
                }
            }

            col = col + vec4(tcol.r,tcol.g,tcol.b,1.0)*a;
            }
        }
    }

    vec3 shade = light.rgb * lightmix + vec3(1.0-lightmix);
    col.rgb *= shade;

    col.a *= mask.r * opacity;

    col = clamp(col,0.0,1.0);

    gl_FragColor = col;
}
