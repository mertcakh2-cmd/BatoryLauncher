#include <stdio.h>

const char* botory_core_status(void) {
    return "Native C/C++ engine initialized";
}

const char* botory_architecture(void) {

#if defined(__aarch64__)
    return "ARM64";
#elif defined(__x86_64__)
    return "x86_64";
#elif defined(__arm__)
    return "ARM32";
#else
    return "Unknown architecture";
#endif

}

int botory_initialize(void) {
    return 0;
}
