cmake_minimum_required(VERSION 3.22.1)

project(botory LANGUAGES C CXX)

add_library(
    botory
    SHARED

    native-lib.cpp
    launcher_core.c

    graphics/renderer_manager.cpp
)

target_compile_features(
    botory
    PRIVATE
    cxx_std_17
)

find_library(
    log-lib
    log
)

target_link_libraries(
    botory
    ${log-lib}
    dl
)
