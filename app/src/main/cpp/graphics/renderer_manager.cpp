#include "renderer_manager.h"

#include <dlfcn.h>
#include <unistd.h>
#include <cstdlib>
#include <string>
#include <mutex>

namespace BotoryGraphics {

    static void* gl4esHandle = nullptr;

    static std::string selectedRenderer = "DEFAULT";

    static std::string rendererStatus =
        "No renderer initialized";

    static std::mutex rendererMutex;

    static bool fileExists(const std::string& path) {
        return access(path.c_str(), R_OK) == 0;
    }

    bool initialize(
        const std::string& renderer,
        const std::string& libraryDirectory
    ) {

        std::lock_guard<std::mutex> lock(rendererMutex);

        if (gl4esHandle != nullptr) {
            dlclose(gl4esHandle);
            gl4esHandle = nullptr;
        }

        if (renderer == "DEFAULT") {

            selectedRenderer = "DEFAULT";
            rendererStatus = "Using Android system graphics";

            return true;
        }

        if (renderer == "GL4ES") {

            std::string library =
                libraryDirectory + "/GL4ES/libGL.so.1";

            if (!fileExists(library)) {

                rendererStatus =
                    "GL4ES library missing: libGL.so.1";

                return false;
            }

            gl4esHandle = dlopen(
                library.c_str(),
                RTLD_NOW | RTLD_GLOBAL
            );

            if (!gl4esHandle) {

                rendererStatus =
                    std::string("GL4ES loading failed: ") +
                    dlerror();

                return false;
            }

            selectedRenderer = "GL4ES";

            rendererStatus =
                "GL4ES native library loaded";

            return true;
        }

        if (renderer == "ZINK") {

            const std::string mesaDirectory =
                libraryDirectory + "/ZINK";

            const std::string egl =
                mesaDirectory + "/libEGL.so";

            const std::string vulkan =
                mesaDirectory + "/libvulkan.so";

            if (!fileExists(egl) ||
                !fileExists(vulkan)) {

                rendererStatus =
                    "Zink requires a complete Mesa runtime";

                return false;
            }

            rendererStatus =
                "Mesa runtime detected; Zink initialization pending";

            return false;
        }

        rendererStatus = "Unsupported renderer";

        return false;
    }

    void shutdown() {

        std::lock_guard<std::mutex> lock(rendererMutex);

        if (gl4esHandle) {

            dlclose(gl4esHandle);

            gl4esHandle = nullptr;
        }

        selectedRenderer = "DEFAULT";

        rendererStatus = "Renderer unloaded";
    }

    std::string getStatus() {
        return rendererStatus;
    }

    std::string getSelectedRenderer() {
        return selectedRenderer;
    }

    bool isAvailable(const std::string& renderer) {

        if (renderer == "DEFAULT") {
            return true;
        }

        return false;
    }

}
