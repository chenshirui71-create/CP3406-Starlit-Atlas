"""Best-effort live diagnostics; never a substitute for deterministic contract tests."""
import json,time,urllib.request,urllib.error
stamp=int(time.time())
checks={
 'NASA APOD demo':('https://science.nasa.gov/wp-json/wp/v2/apod-basic/?per_page=1&api_key=DEMO_KEY',['date','title','media_type']),
 'Open-Meteo city search':('https://geocoding-api.open-meteo.com/v1/search?name=London&count=1&language=en&format=json',['results']),
 'Open-Meteo forecast':('https://api.open-meteo.com/v1/forecast?latitude=1.3&longitude=103.8&timezone=Asia%2FSingapore&hourly=cloud_cover,precipitation_probability&daily=sunrise,sunset&forecast_days=2&timeformat=unixtime',['hourly','daily','timezone']),
 'ISS track':('https://api.wheretheiss.at/v1/satellites/25544/positions?timestamps='+','.join(str(stamp+i*600) for i in range(10))+'&units=kilometers',None)
}
for name,(url,fields) in checks.items():
 try:
  with urllib.request.urlopen(urllib.request.Request(url,headers={'User-Agent':'StarlitAtlas-IntegrationCheck/0.9'}),timeout=15) as response:
   result=json.loads(response.read(1500000))
   if name.startswith('NASA'):assert isinstance(result,list) and result;result=result[0]
   if fields:assert all(f in result for f in fields)
   else:assert len(result)==10 and all(r.get('id')==25544 for r in result)
   extra=('; media='+str(result.get('media_type'))+'; date='+str(result.get('date'))) if name.startswith('NASA') else ''
   print('LIVE_API_OK',name+extra)
 except urllib.error.HTTPError as e:print('LIVE_API_UNAVAILABLE',name,'HTTP',e.code)
 except Exception as e:print('LIVE_API_UNAVAILABLE',name,type(e).__name__)
