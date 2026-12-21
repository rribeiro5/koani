package io.github.rribeiro5.koani.anime.dto

object AnimeResponses {
    val ANIME_LIST = """
        {
          "data": [
            {
              "node": {
                "id": 1,
                "title": "Cowboy Bebop",
                "main_picture": {
                  "medium": "https://api-cdn.myanimelist.net/images/anime/4/19644.jpg",
                  "large": "https://api-cdn.myanimelist.net/images/anime/4/19644l.jpg"
                }
              }
            }
          ],
          "paging": {
            "next": "https://api.myanimelist.net/v2/anime?offset=1"
          }
        }
    """.trimIndent()

    val ANIME_DETAILS = """
        {
          "id": 1,
          "title": "Cowboy Bebop",
          "main_picture": {
            "medium": "https://api-cdn.myanimelist.net/images/anime/4/19644.jpg",
            "large": "https://api-cdn.myanimelist.net/images/anime/4/19644l.jpg"
          }
        }
    """.trimIndent()

    val ANIME_RANKING = """
        {
          "data": [
            {
              "node": {
                "id": 1,
                "title": "Cowboy Bebop"
              },
              "ranking": {
                "rank": 1,
                "previous_rank": 2
              }
            }
          ],
          "paging": {}
        }
    """.trimIndent()

    val SEASONAL_ANIME = """
        {
          "data": [
            {
              "node": {
                "id": 1,
                "title": "Cowboy Bebop"
              }
            }
          ],
          "paging": {}
        }
    """.trimIndent()

    val SUGGESTED_ANIME = """
        {
          "data": [
            {
              "node": {
                "id": 1,
                "title": "Cowboy Bebop"
              }
            }
          ],
          "paging": {}
        }
    """.trimIndent()

    val USER_ANIME_LIST = """
        {
          "data": [
            {
              "node": {
                "id": 1,
                "title": "Cowboy Bebop"
              },
              "list_status": {
                "status": "watching",
                "score": 10,
                "num_episodes_watched": 5,
                "is_rewatching": false,
                "updated_at": "2023-01-01T00:00:00Z"
              }
            }
          ],
          "paging": {
            "next": "https://api.myanimelist.net/v2/users/@me/animelist?offset=1"
          }
        }
    """.trimIndent()

    val UPDATE_USER_ANIME_LIST_STATUS = """
        {
          "status": "watching",
          "score": 10,
          "num_episodes_watched": 5,
          "is_rewatching": false,
          "updated_at": "2023-01-01T00:00:00Z"
        }
    """.trimIndent()

    val ANIME_CHARACTERS = """
        {
          "data": [
            {
              "node": {
                "id": 66171,
                "first_name": "Kyouko",
                "last_name": "Hori",
                "alternative_name": "",
                "main_picture": {
                  "medium": "https://cdn.myanimelist.net/images/characters/16/318188.jpg"
                },
                "biography": "Age: 17",
                "num_favorites": 13026
              },
              "role": "Main"
            }
          ],
          "paging": {
            "next": "https://api.myanimelist.net/v2/anime/42897/characters?offset=1&limit=1"
          }
        }
    """.trimIndent()
}
