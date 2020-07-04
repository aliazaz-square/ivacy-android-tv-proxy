cmake_minimum_required(VERSION 3.4.1)

add_library(StringsValues SHARED
            StringsValues.c)

# Include libraries needed for StringsValues lib
target_link_libraries(StringsValues
                      android
                      log)
