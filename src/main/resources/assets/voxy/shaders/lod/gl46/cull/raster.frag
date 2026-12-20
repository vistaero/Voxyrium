#version 460 core
#define VISIBILITY_BUFFER_BINDING 2
layout(binding = VISIBILITY_BUFFER_BINDING, std430) restrict buffer VisibilityBuffer {
    uint visibilityData[];
};

layout(early_fragment_tests) in;

flat in uint id;
flat in uint value;
//out vec4 colour;

void main() {
    #ifdef VOXY_VULKAN
    atomicExchange(visibilityData[id], value);
    #else
    visibilityData[id] = value;
    #endif
    //colour = vec4(float(id&7u)/7, float((id>>3)&7u)/7, float((id>>6)&7u)/7, 1);
}
