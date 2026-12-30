# Whose the elevation data is

This module reads the Earth's heights from the **Copernicus DEM GLO-30**. None of that data is in this repository:
the files are fetched into a cache folder in the user's home (`~/.innocent-melons/elevation/copernicus-glo30`, or
wherever `-Delevation.cache=` says) by `Fetch`, from the Copernicus DEM's public store on Amazon
(`copernicus-dem-30m`).

That store says of it: GLO-30 Public is available on a free basis for the general public under the terms and
conditions of the Copernicus DEM licence, published at
`https://spacedata.copernicus.eu/en/web/guest/collections/copernicus-digital-elevation-model/#Licencing`.

The notice the licence asks to be shown with anything made from the data, as remembered and **to be checked against
the licence's own text before anything made from it is given to anyone else**:

> produced using Copernicus WorldDEM-30 © DLR e.V. 2010-2014 and © Airbus Defence and Space GmbH 2014-2018 provided
> under COPERNICUS by the European Union and ESA; all rights reserved.

# Whose the peaks' names are

The names of peaks come from **OpenStreetMap**. None of that data is in this repository either: `NamesFetch` asks
the public Overpass service for the peaks within a place's corners and keeps the answer in a cache folder in the
user's home (`~/.innocent-melons/names/osm-peaks`, or wherever `-Dnames.cache=` says).

OpenStreetMap's data is © OpenStreetMap contributors, available under the Open Database Licence
(`https://www.openstreetmap.org/copyright`). Anything shown that is made from it is to say so.

## Land cover

What covers the ground of a real place may be read from ESA WorldCover 10 m 2021 v200, kept in a cache outside this repository and never in it. It is © ESA WorldCover project 2021, contains modified Copernicus Sentinel data (2021) processed by the ESA WorldCover consortium, and is offered under the Creative Commons Attribution 4.0 International licence. This notice is written from memory of its terms and its download page, and is to be checked against them before anything made from the data is given to anyone.

## The heights of trees

How high the trees of a real place are may be read from the ETH Global Canopy Height map for 2020, by Lang, Jetz, Schindler and Wegner of ETH Zurich, kept in a cache outside this repository and never in it. It is offered under the Creative Commons Attribution 4.0 International licence. This too is written from memory and is to be checked before anything made from the data is given to anyone.

## Waters and shores

The outlines of a place's lakes and rivers come from **OpenStreetMap**, as its peaks' names do and on the same terms, and are kept in a cache outside this repository.

## Heights a country has surveyed itself

Where the cache has them, a place's heights are taken from its country's own survey (`~/.innocent-melons/elevation/<whose>-dtm-<how fine>`, or `-lidar-` for `-dtm-`, or wherever `-Dsurveys.cache=` says). None of that data is in this repository. So far there are two:

- **South Tyrol**, `bolzano-dtm-2.5m`: the digital terrain model at 2.5 m of the Autonomous Province of Bolzano, from its open geodata catalogue (`https://geonetwork1.civis.bz.it/geonetwork/srv/api/records/p_bz:Elevation:DigitalTerrainModel-2.5m`), which offers it under CC0.
- **England**, `england-lidar-1m`: the LIDAR Composite Digital Terrain Model of 2022 at 1 m of the Environment Agency (`https://environment.data.gov.uk/dataset/13787b9a-26a4-4775-8523-806d13af58fc`), in sheets of 5 km fetched by hand from its survey download page: `SP64se` and `SP64sw`, flown in the first months of 2019. It is offered under the Open Government Licence v3.0, and asks that this be shown with what is made from it: © Environment Agency copyright and/or database right 2022. All rights reserved.

## Roads, airfields, circuits and plantations

Where a place's roads, railways, airfields, racing circuits and oil palms are comes from **OpenStreetMap** too, on the same terms, fetched by `WaysFetch` and kept in a cache outside this repository (`~/.innocent-melons/ways/osm-ways`, or wherever `-Dways.cache=` says).
