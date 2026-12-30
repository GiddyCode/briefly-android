"""Synthetic local wire. Start at 18, then expose story 19 by touching work/publish."""
import json
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from urllib.parse import parse_qs, urlsplit

COPY = """Water|A second life for rooftop rain|Four schools connected their downpipes to garden tanks.|Pupils will record water levels each Friday and compare them with rainfall in the playground.
Culture|Choirs take over the ferry hall|Singers met at the old ticket office on Sunday.|A second rehearsal will test the acoustics from the upper gallery before seats are allocated.
Transit|A shorter walk between platforms|The eastern ramp opened to commuters this morning.|The route bypasses two crossings and stays open until the last train leaves.
Food|Market kitchens share the harvest|Six cooks pooled their surplus tomatoes for a community supper.|Volunteers served the final bowls with bread baked next door.
Design|A map you can read by touch|Raised lines mark paths through the botanical garden.|Visitors helped choose textures for water, stone and gravel during three public workshops.
Science|A night survey counts moths|Teams hung white sheets beside the canal after dusk.|The same teams will return at the next new moon to repeat the count.
City|The clock returns to Market Square|A restored brass dial was lifted into place at dawn.|The clock will run silently for a week while engineers adjust the chimes.
Books|Library shelves move outdoors|A folding bookcase appeared beneath the station awning.|Readers can return borrowed copies to any branch or bring them back next Saturday.
Transit|New signs trace a quieter cycle route|Blue arrows now lead riders along the orchard wall.|The pilot diverts bicycles around the busy loading bays during trading hours.
Culture|Printmakers open their studios|Visitors pulled their first proofs on a century-old press.|The workshop used offcuts from a local bindery and inks mixed on site.
Water|Reeds return to the south bank|Gardeners planted a protective strip along the river.|A floating barrier will shelter the roots from passing boats until spring.
Sport|Courtyard courts reopen at sunset|The first evening games drew three neighbourhood teams.|Low lights point toward the playing surface to keep nearby windows dark.
Science|Students chart the sound of traffic|A class measured street noise along the bus corridor.|Their hand-drawn map shows how the readings change behind a row of shops.
Food|A bakery brings back the grain mill|A stone mill now turns behind the shop window.|Bakers will try small batches of local wheat before changing the house loaf.
Design|Old sails become market shade|Canvas from retired boats now covers the fruit stalls.|Sailmakers added vents to let warm air escape without exposing the produce to direct sun.
Nature|Swifts nest above the tram depot|Observers counted four occupied boxes on the western wall.|The maintenance crew will wait until the birds leave before repainting the eaves.
City|A pocket park grows on vacant land|Residents opened a small garden between two apartment blocks.|A rota of neighbours will water the young trees using a shared tap in the courtyard.
Transit|The river ferry returns at dawn|The first boat crossed the harbour just before sunrise, carrying bicycles and baskets of fresh bread.|At the far pier, a new floating ramp rose with the tide. Crews will log boarding times for a week before setting the permanent timetable.
City|Footbridge opens across the canal|Walkers crossed the new timber span at noon.|The bridge links the towpath to the ferry stop for the first time in five years."""


def page(limit, before=None, after=None):
    rows = []
    for i, line in enumerate(COPY.splitlines()[:limit], 1):
        section, title, lead, end = line.split('|')
        if (before is None or i < before) and (after is None or i > after):
            rows.append(dict(id=i, section=section, title=title, body=lead + '\n\n' + end))
    return (rows if after is not None else rows[::-1])[:6]


class Handler(BaseHTTPRequestHandler):
    def do_GET(self):
        url = urlsplit(self.path)
        if url.path != '/stories':
            return self.send_error(404)
        try:
            params = parse_qs(url.query, strict_parsing=True, keep_blank_values=True)
            if len(params) > 1 or params.keys() - {'before', 'after'}:
                raise ValueError
            args = {k: int(v[0]) for k, v in params.items() if len(v) == 1}
            if len(args) != len(params) or any(v <= 0 for v in args.values()):
                raise ValueError
        except ValueError:
            return self.send_error(400)
        data = json.dumps(page(19 if Path('work/publish').exists() else 18, **args)).encode()
        self.send_response(200)
        self.send_header('Content-Type', 'application/json')
        self.send_header('Content-Length', str(len(data)))
        self.end_headers()
        self.wfile.write(data)


if __name__ == '__main__':
    ThreadingHTTPServer(('127.0.0.1', 8765), Handler).serve_forever()
