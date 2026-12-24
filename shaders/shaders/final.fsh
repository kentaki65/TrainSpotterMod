#version 120
#extension GL_ARB_shader_texture_lod : enable

const bool colortex0MipmapEnabled = true;

const int MAX_SUBJECTS = 15;

uniform sampler2D colortex0;
uniform sampler2D depthtex0;
uniform sampler2D colortex2;

uniform mat4 gbufferProjection;
uniform mat4 gbufferProjectionInverse;
uniform mat4 gbufferModelView;
uniform mat4 gbufferModelViewInverse;

uniform int camActive;
uniform float camExposure;
uniform float camPitch;
uniform vec2 camBlurRotation;

uniform int camSubjectCount;
uniform vec3 camSubjectCenter[MAX_SUBJECTS];
uniform vec3 camSubjectHalfSize[MAX_SUBJECTS];
uniform vec3 camSubjectMove[MAX_SUBJECTS];
uniform float camSubjectYaw[MAX_SUBJECTS];

varying vec2 texcoord;

vec3 getViewPosition(vec2 up, float depth) {
    vec4 ndc = vec4(up * 2.0 - 1.0, depth * 2.0 - 1.0, 1);
    vec4 view = gbufferProjectionInverse * ndc;

    return view.xyz / view.w;
}

mat3 rotateX(float angle) {
    float c = cos(angle);
    float s = sin(angle);

    return mat3(1, 0, 0, 0, c, s, 0, -s, c);
}

mat3 rotateY(float angle) {
    float c = cos(angle);
    float s = sin(angle);

    return mat3(c, 0, -s, 0, 1, 0, s, 0, c);
}

vec2 reProject(vec3 view, vec3 move, float t) {
    vec3 moved = view + move * t;
    vec2 delta = camBlurRotation * t;
    mat3 rotation = rotateX(camPitch + delta.y) * rotateY(delta.x) * rotateX(-camPitch);

    vec3 rotatedView = rotation * moved;
    vec4 clip = gbufferProjection * vec4(rotatedView, 1.0);

    clip /= clip.w;

    return clip.xy * 0.5 + 0.5;
}

vec3 getWorld(vec2 uv) {
    float depth = texture2D(depthtex0, uv).r;
    vec3 view = getViewPosition(uv, depth);
    return (gbufferModelViewInverse * vec4(view, 1.0)).xyz;
}

int findSubject(vec2 texcoord) {
    bool isEntity = texture2D(colortex2, texcoord).r > 0.5;
    if(!isEntity)
        return -1;

    vec3 world = getWorld(texcoord);

    for(int i = 0; i < MAX_SUBJECTS; i++) {
        if(i >= camSubjectCount)
            break;

        vec3 local = rotateY(camSubjectYaw[i]) * (world - camSubjectCenter[i]);

        bool isInside = abs(local.x) <= camSubjectHalfSize[i].x && abs(local.y) <= camSubjectHalfSize[i].y && abs(local.z) <= camSubjectHalfSize[i].z;

        if(isInside) {
            return i;
        }
    }
    return -1;
}


void main() {
    vec4 color = texture2D(colortex0, texcoord);

    if(camActive == 1) {
        const int N = 32;

        vec3 totalColor = vec3(0.0);
        float depth = texture2D(depthtex0, texcoord).r;
        vec3 view = getViewPosition(texcoord, depth);

        int index = findSubject(texcoord);
        bool isInside = index >= 0;

        vec3 move = isInside ? mat3(gbufferModelView) * camSubjectMove[index] : vec3(0.0);

        vec2 subjStartUV = reProject(view, move, -0.5);
        vec2 subjEndUV = reProject(view, move, 0.5);

        vec2 bgStartUV = reProject(view, vec3(0.0), -0.5);
        vec2 bgEndUV = reProject(view, vec3(0.0), 0.5);

        vec2 bg = bgEndUV - bgStartUV;
        vec2 subj = subjEndUV - subjStartUV;

        float bgLen = length(bg);
        float subjLen = length(subj);

        float ratio = subjLen / max(bgLen, 0.00001);

        float k = smoothstep(0.15, 0.6, ratio);

        vec2 startUV = mix(texcoord, subjStartUV, k);
        vec2 endUV = mix(texcoord, subjEndUV, k);

        int total = 0;

        for(int i = 0; i < N; i++) {
            float t = (float(i) + 0.5) / float(N);
            vec2 uv = mix(startUV, endUV, t);

            if(!isInside && findSubject(uv) >= 0)
                continue;

            vec3 color = texture2DLod(colortex0, uv, 0.0).rgb;

            color = pow(color, vec3(2.2));
            totalColor += color;
            total++;
        }

        if(total == 0) {
            totalColor = pow(color.rgb, vec3(2.2));
            total = 1;
        }

        totalColor /= float(total);
        totalColor *= camExposure;

        totalColor = pow(totalColor, vec3(1.0 / 2.2));
        gl_FragColor = vec4(totalColor, 1.0);
    } else {
        vec4 outputColor = color;

        if(camActive == 1) {
            outputColor.rgb = pow(outputColor.rgb, vec3(2.2));
            outputColor.rgb *= camExposure;
            outputColor.rgb = pow(outputColor.rgb, vec3(1.0 / 2.2));
        }

        gl_FragColor = outputColor;
    }
}