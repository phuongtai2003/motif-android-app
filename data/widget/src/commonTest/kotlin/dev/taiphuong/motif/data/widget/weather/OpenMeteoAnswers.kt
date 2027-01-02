package dev.taiphuong.motif.data.widget.weather

internal const val COPENHAGEN_ANSWER = """
{
  "results": [
    {
      "name": "Copenhagen", "latitude": 55.67594, "longitude": 12.56553,
      "feature_code": "PPLC", "timezone": "Europe/Copenhagen",
      "country": "Denmark", "admin1": "Capital Region"
    },
    {
      "name": "Copenhagen", "latitude": 43.8934, "longitude": -75.67353,
      "feature_code": "PPL", "timezone": "America/New_York",
      "country": "United States", "admin1": "New York"
    },
    {
      "name": "Copenhagen", "latitude": -30.04881, "longitude": 26.75299,
      "feature_code": "PPL", "timezone": "Africa/Johannesburg",
      "country": "South Africa", "admin1": "Free State"
    },
    {
      "name": "Copenhagen", "latitude": 32.02377, "longitude": -92.03902,
      "feature_code": "PPL", "timezone": "America/Chicago",
      "country": "United States", "admin1": "Louisiana"
    },
    {
      "name": "Copenhagen", "latitude": 42.67735, "longitude": -80.98534,
      "feature_code": "PPL", "timezone": "America/Toronto",
      "country": "Canada", "admin1": "Ontario"
    },
    {
      "name": "Copenhagen", "latitude": 53.18521, "longitude": -3.42078,
      "feature_code": "PPLX", "timezone": "Europe/London",
      "country": "United Kingdom", "admin1": "Wales"
    },
    {
      "name": "Copenhagen Dam", "latitude": 46.96494, "longitude": -112.88088,
      "feature_code": "DAM", "timezone": "America/Denver",
      "country": "United States", "admin1": "Montana"
    },
    {
      "name": "Copenhagen Beach", "latitude": 45.98358, "longitude": -86.29431,
      "feature_code": "PPL", "timezone": "America/Detroit",
      "country": "United States", "admin1": "Michigan"
    },
    {
      "name": "Copenhagen Island", "latitude": 48.64987, "longitude": -93.16698,
      "feature_code": "ISL", "timezone": "America/Winnipeg",
      "country": "Canada", "admin1": "Ontario"
    },
    {
      "name": "Copenhagen Airport", "latitude": 55.61792, "longitude": 12.65597,
      "feature_code": "AIRP", "timezone": "Europe/Copenhagen",
      "country": "Denmark", "admin1": "Capital Region"
    }
  ],
  "generationtime_ms": 0.084241
}
"""

internal const val SPRINGFIELD_ANSWER = """
{
  "results": [
    {
      "name": "Springfield", "latitude": 37.21533, "longitude": -93.29824,
      "feature_code": "PPLA2", "timezone": "America/Chicago",
      "country": "United States", "admin1": "Missouri"
    },
    {
      "name": "Springfield", "latitude": 39.80172, "longitude": -89.64371,
      "feature_code": "PPLA", "timezone": "America/Chicago",
      "country": "United States", "admin1": "Illinois"
    },
    {
      "name": "Springfield", "latitude": 42.10148, "longitude": -72.58981,
      "feature_code": "PPL", "timezone": "America/New_York",
      "country": "United States", "admin1": "Massachusetts"
    },
    {
      "name": "Springfield", "latitude": 39.92423, "longitude": -83.80882,
      "feature_code": "PPLA2", "timezone": "America/New_York",
      "country": "United States", "admin1": "Ohio"
    },
    {
      "name": "Springfield", "latitude": 36.50921, "longitude": -86.885,
      "feature_code": "PPLA2", "timezone": "America/Chicago",
      "country": "United States", "admin1": "Tennessee"
    },
    {
      "name": "Springfield", "latitude": 37.68534, "longitude": -85.22218,
      "feature_code": "PPLA2", "timezone": "America/New_York",
      "country": "United States", "admin1": "Kentucky"
    },
    {
      "name": "Springfield", "latitude": 32.37241, "longitude": -81.3115,
      "feature_code": "PPLA2", "timezone": "America/New_York",
      "country": "United States", "admin1": "Georgia"
    },
    {
      "name": "Springfield", "latitude": 37.40835, "longitude": -102.61436,
      "feature_code": "PPLA2", "timezone": "America/Denver",
      "country": "United States", "admin1": "Colorado"
    },
    {
      "name": "Springfield", "latitude": 44.04624, "longitude": -123.02203,
      "feature_code": "PPL", "timezone": "America/Los_Angeles",
      "country": "United States", "admin1": "Oregon"
    },
    {
      "name": "Springfield", "latitude": 38.78928, "longitude": -77.1872,
      "feature_code": "PPL", "timezone": "America/New_York",
      "country": "United States", "admin1": "Virginia"
    }
  ],
  "generationtime_ms": 0.084241
}
"""

internal const val HO_CHI_MINH_CITY_ANSWER = """
{
  "results": [
    {
      "name": "Thành phố Hồ Chí Minh", "latitude": 10.82302, "longitude": 106.62965,
      "feature_code": "PPL", "timezone": "Asia/Ho_Chi_Minh",
      "country": "Việt Nam", "admin1": "Thành phố Hồ Chí Minh"
    }
  ],
  "generationtime_ms": 0.084241
}
"""

internal const val NO_CITY_ANSWER = """{"generationtime_ms":0.084241}"""

internal const val KOLKATA_FORECAST_ANSWER = """
{
  "latitude": 22.601053,
  "longitude": 88.31776,
  "generationtime_ms": 0.11134147644042969,
  "utc_offset_seconds": 19800,
  "timezone": "Asia/Kolkata",
  "timezone_abbreviation": "GMT+5:30",
  "elevation": 12.0,
  "hourly_units": {"time": "unixtime", "temperature_2m": "°C", "weather_code": "wmo code", "is_day": ""},
  "hourly": {
    "time": [
      1798828200, 1798831800, 1798835400, 1798839000, 1798842600, 1798846200, 1798849800, 1798853400, 1798857000,
      1798860600, 1798864200, 1798867800, 1798871400, 1798875000, 1798878600, 1798882200, 1798885800, 1798889400,
      1798893000, 1798896600, 1798900200, 1798903800, 1798907400, 1798911000, 1798914600, 1798918200, 1798921800,
      1798925400, 1798929000, 1798932600, 1798936200, 1798939800, 1798943400, 1798947000, 1798950600, 1798954200,
      1798957800, 1798961400, 1798965000, 1798968600, 1798972200, 1798975800, 1798979400, 1798983000, 1798986600,
      1798990200, 1798993800, 1798997400, 1799001000, 1799004600, 1799008200, 1799011800, 1799015400, 1799019000,
      1799022600, 1799026200, 1799029800, 1799033400, 1799037000, 1799040600, 1799044200, 1799047800, 1799051400,
      1799055000, 1799058600, 1799062200, 1799065800, 1799069400, 1799073000, 1799076600, 1799080200, 1799083800,
      1799087400, 1799091000, 1799094600, 1799098200, 1799101800, 1799105400, 1799109000, 1799112600, 1799116200,
      1799119800, 1799123400, 1799127000, 1799130600, 1799134200, 1799137800, 1799141400, 1799145000, 1799148600,
      1799152200, 1799155800, 1799159400, 1799163000, 1799166600, 1799170200, 1799173800, 1799177400, 1799181000,
      1799184600, 1799188200, 1799191800, 1799195400, 1799199000, 1799202600, 1799206200, 1799209800, 1799213400,
      1799217000, 1799220600, 1799224200, 1799227800, 1799231400, 1799235000, 1799238600, 1799242200, 1799245800,
      1799249400, 1799253000, 1799256600, 1799260200, 1799263800, 1799267400, 1799271000, 1799274600, 1799278200,
      1799281800, 1799285400, 1799289000, 1799292600, 1799296200, 1799299800, 1799303400, 1799307000, 1799310600,
      1799314200, 1799317800, 1799321400, 1799325000, 1799328600, 1799332200, 1799335800, 1799339400, 1799343000,
      1799346600, 1799350200, 1799353800, 1799357400, 1799361000, 1799364600, 1799368200, 1799371800, 1799375400,
      1799379000, 1799382600, 1799386200, 1799389800, 1799393400, 1799397000, 1799400600, 1799404200, 1799407800,
      1799411400, 1799415000, 1799418600, 1799422200, 1799425800, 1799429400, 1799433000, 1799436600, 1799440200,
      1799443800, 1799447400, 1799451000, 1799454600, 1799458200, 1799461800, 1799465400, 1799469000, 1799472600,
      1799476200, 1799479800, 1799483400, 1799487000, 1799490600, 1799494200, 1799497800, 1799501400, 1799505000,
      1799508600, 1799512200, 1799515800
    ],
    "temperature_2m": [
      16.8, 16.4, 15.8, 15.4, 14.8, 14.6, 14.1, 14.9, 16.5, 18.4, 20.1, 21.3, 22.2, 22.8, 22.9, 22.7, 21.5, 20.2,
      19.4, 18.8, 18.1, 17.5, 17.0, 16.5, 16.1, 15.6, 15.2, 14.9, 14.6, 14.2, 13.9, 14.8, 16.4, 18.4, 20.3, 21.7,
      22.6, 23.3, 23.4, 23.0, 21.8, 20.2, 19.8, 19.4, 18.7, 17.6, 17.0, 16.6, 16.2, 15.9, 15.8, 15.3, 14.9, 14.5,
      14.2, 15.4, 17.3, 19.7, 21.8, 23.3, 24.1, 24.6, 24.6, 24.2, 22.9, 21.4, 20.7, 20.0, 19.5, 19.1, 18.7, 18.4,
      18.1, 17.8, 16.9, 16.1, 15.6, 15.0, 14.6, 16.1, 18.4, 20.9, 22.7, 24.0, 24.8, 25.3, 25.4, 25.0, 24.0, 22.4,
      21.5, 20.7, 20.0, 19.4, 19.1, 18.7, 18.2, 17.7, 17.2, 16.8, 16.5, 16.3, 16.3, 16.5, 17.3, 19.4, 22.0, 24.1,
      25.1, 25.6, 25.5, 24.9, 23.8, 22.7, 22.0, 21.4, 20.7, 20.0, 19.3, 18.7, 18.2, 17.8, 17.4, 16.9, 16.5, 16.4,
      17.0, 17.9, 19.1, 20.8, 22.7, 24.2, 25.1, 25.6, 25.6, 24.9, 23.7, 22.6, 21.8, 21.2, 20.5, 19.9, 19.3, 18.7,
      18.3, 18.0, 17.7, 16.6, 16.5, 16.7, 17.6, 18.9, 20.6, 22.3, 23.7, 24.5, 24.8, 24.8, 24.4, 24.0, 23.4, 22.9,
      22.4, 21.9, 21.2, 20.6, 19.9, 19.3, 18.5, 17.6, 16.7, 15.9, 15.5, 15.7, 16.6, 18.2, 20.1, 22.1, 23.8, 24.9,
      25.3, 25.2, 24.9, 24.4, 23.8, 23.3, 22.8, 22.2, 21.5, 20.8, 20.1, 19.6
    ],
    "weather_code": [
      0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 0, 0, 1, 1, 2, 2,
      2, 3, 3, 3, 3, 3, 3, 2, 2, 1, 1, 1, 1, 0, 1, 1, 2, 2, 2, 2, 3, 2, 2, 2, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
      0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 3, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 45, 45, 45, 45, 2, 1, 0, 0,
      0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
      0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 2, 2, 3, 45, 45, 45, 2, 1, 0, 0, 0, 0,
      0, 0, 0, 0, 0, 0, 0, 0, 0, 0
    ],
    "is_day": [
      0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 1, 1,
      1, 1, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0,
      0, 0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1,
      1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
      0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1,
      0, 0, 0, 0, 0, 0, 0
    ]
  }
}
"""

internal const val ERROR_ANSWER =
    """{"error":true,"reason":"Latitude must be in range of -90 to 90°. Given: 555.0."}"""
