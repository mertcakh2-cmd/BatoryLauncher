#pragma once

#include <string>

namespace BotoryGraphics {

    enum class Renderer {
        DEFAULT,
        GL4ES,
        ZINK
    };

    bool initialize(
        const std::string& renderer,
        const std::string& libraryDirectory
    );

    void shutdown();

    std::string getStatus();

    std::string getSelectedRenderer();

    bool isAvailable(const std::string& renderer);

}
