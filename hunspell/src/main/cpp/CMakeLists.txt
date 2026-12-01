cmake_minimum_required(VERSION 3.22)

project(sandfly_hunspell CXX)

set(CMAKE_CXX_STANDARD 17)
set(HUNSPELL_DIR ${CMAKE_CURRENT_SOURCE_DIR}/hunspell)

# Hunspell 1.7.6 (https://github.com/hunspell/hunspell), its src/hunspell directory, under the
# MPL 1.1, GPL 2 or LGPL 2.1 (COPYING.MPL, COPYING, COPYING.LESSER there).
add_library(sandfly_hunspell SHARED
    ${HUNSPELL_DIR}/affentry.cxx
    ${HUNSPELL_DIR}/affixmgr.cxx
    ${HUNSPELL_DIR}/csutil.cxx
    ${HUNSPELL_DIR}/filemgr.cxx
    ${HUNSPELL_DIR}/hashmgr.cxx
    ${HUNSPELL_DIR}/hunspell.cxx
    ${HUNSPELL_DIR}/hunspelltrace.cxx
    ${HUNSPELL_DIR}/hunzip.cxx
    ${HUNSPELL_DIR}/phonet.cxx
    ${HUNSPELL_DIR}/replist.cxx
    ${HUNSPELL_DIR}/suggestmgr.cxx
    hunspell_jni.cpp)
target_include_directories(sandfly_hunspell PRIVATE ${HUNSPELL_DIR})
target_compile_definitions(sandfly_hunspell PRIVATE HUNSPELL_STATIC)
target_compile_options(sandfly_hunspell PRIVATE -O2 -fvisibility=hidden -ffunction-sections -fdata-sections -w)
target_link_options(sandfly_hunspell PRIVATE -Wl,--gc-sections -Wl,--exclude-libs,ALL)
