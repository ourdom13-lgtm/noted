import asyncio, pathlib
from playwright.async_api import async_playwright
async def main():
    f = pathlib.Path(__file__).parent / "contact-sheet.html"
    async with async_playwright() as p:
        b = await p.chromium.launch()
        pg = await b.new_page(viewport={"width": 1180, "height": 900}, device_scale_factor=2)
        await pg.goto("file://" + str(f))
        await pg.wait_for_timeout(400)
        await pg.screenshot(path=str(f.with_suffix(".png")), full_page=True)
        await b.close()
asyncio.run(main())
