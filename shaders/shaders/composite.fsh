#version 120
#extension GL_ARB_shader_texture_lod : enable

const bool colortex0MipmapEnabled = true;

uniform sampler2D colortex0;
uniform sampler2D depthtex0;

uniform int camActive;
uniform float camAperture;
uniform float camFocusDistance;
uniform float camFocalLength;

uniform float near;
uniform float far;
uniform float viewHeight;
uniform float viewWidth;

varying vec2 texcoord;

/* DRAWBUFFERS:0 */

float depthToDist(float depth) {
  if(depth >= 1.0) {
    return 10000.0;
  }

  float z = depth * 2.0 - 1.0;
  float viewDist = 2.0 * near * far / (far + near - z * (far - near));

  return viewDist;
}

void main() {
  vec4 color = texture2D(colortex0, texcoord);

  const float MAX_RADIUS = 64.0;
  const int SAMPLES = 64;

  float sensorH = 0.015;
  float focusDist = camFocusDistance;
  float fNumber = camAperture;

  float f = camFocalLength;

  if(camActive == 1 && f > 0.0 && camAperture > 0.0 && focusDist > f) {
    float depth = depthToDist(texture2D(depthtex0, texcoord).r);

      //f² / (N × (s − f)) × |d − s| / d
    float c = f * f / (fNumber * (focusDist - f)) * abs(depth - focusDist) / depth;
    float p = c / sensorH * viewHeight;

    float totalWeight = 1.0;
    vec3 linearColor = pow(color.rgb, vec3(2.2));
    vec3 sum = linearColor;
    float radius = min(p * 0.5, MAX_RADIUS);

    if(p > 0.5) {
      for(int i = 0; i < SAMPLES; i++) {
        float r = sqrt((float(i) + 0.5) / float(SAMPLES)) * radius;
        float a = float(i) * 2.39996323;
        vec2 offset = vec2(cos(a), sin(a)) * r;

        vec2 sampleUV = texcoord + offset / vec2(viewWidth, viewHeight);
        float spacing = radius * sqrt(3.14159265 / float(SAMPLES));
        float lod = max(0.0, log2(spacing));

        vec4 sampleColor = texture2DLod(colortex0, sampleUV, lod);
        float sampleDepth = depthToDist(texture2D(depthtex0, sampleUV).r);

        float sampleC = f * f / (fNumber * (focusDist - f)) * abs(sampleDepth - focusDist) / sampleDepth;
        float sampleP = sampleC / sensorH * viewHeight;
        float sampleRadius = min(sampleP * 0.5, MAX_RADIUS);

        float dist = length(offset);
        float weight = clamp(sampleRadius - dist + 1.0, 0.0, 1.0);

        sampleColor.rgb = pow(sampleColor.rgb, vec3(2.2));

        sum += sampleColor.rgb * weight;
        totalWeight += weight;
      }

      linearColor = sum / totalWeight;
    }

    color.rgb = pow(linearColor, vec3(1.0 / 2.2));
    gl_FragColor = color;
  } else {
    gl_FragColor = color;
  }
}