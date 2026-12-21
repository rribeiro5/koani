package io.github.rribeiro5.koani.character.dto

internal object CharacterResponses {
    val CHARACTER_DETAILS = """
        {
          "id": 66171,
          "first_name": "Kyouko",
          "last_name": "Hori",
          "alternative_name": "",
          "main_picture": {
            "medium": "https://cdn.myanimelist.net/images/characters/16/318188.jpg"
          },
          "biography": "Age: 17\r\nBirthday: March 25",
          "num_favorites": 13026,
          "animeography": [
            {
              "node": {
                "id": 14753,
                "title": "Hori-san to Miyamura-kun",
                "main_picture": {
                  "medium": "https://cdn.myanimelist.net/images/anime/2/40175.jpg",
                  "large": "https://cdn.myanimelist.net/images/anime/2/40175l.jpg"
                }
              },
              "role": "Main"
            }
          ],
          "pictures": [
            {
              "medium": "https://cdn.myanimelist.net/images/characters/13/187581.jpg"
            }
          ]
        }
    """.trimIndent()
}
