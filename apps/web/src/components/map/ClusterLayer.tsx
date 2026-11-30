import { useEffect, useRef } from 'react';
import L from 'leaflet';
import { MarkerClusterGroup } from 'leaflet.markercluster';
import { useMap } from 'react-leaflet';
import type { SpotDto } from '@ourspots/shared';
import { spotIcon } from './markerIcons';

interface Props {
  spots: SpotDto[];
  onSelect: (spot: SpotDto) => void;
}

/**
 * markercluster wird imperativ eingebunden. Eine React-Wrapper-Bibliothek
 * dafür hinkt den Leaflet-Versionen regelmäßig hinterher; der direkte Weg ist
 * hier kürzer und stabiler.
 */
export function ClusterLayer({ spots, onSelect }: Props): null {
  const map = useMap();
  const onSelectRef = useRef(onSelect);
  onSelectRef.current = onSelect;

  useEffect(() => {
    const group = new MarkerClusterGroup({
      showCoverageOnHover: false,
      maxClusterRadius: 50,
      spiderfyOnMaxZoom: true,
    });

    for (const spot of spots) {
      const marker = L.marker([spot.lat, spot.lon], {
        icon: spotIcon(spot.type, spot.rating),
        title: spot.name,
      });
      marker.on('click', () => onSelectRef.current(spot));
      group.addLayer(marker);
    }

    // @types/leaflet kennt noch die Generics von Leaflet 1.x, leaflet.markercluster@2
    // die von 2.x; strukturell ist die Gruppe aber ein ganz normaler Layer.
    const layer = group as unknown as L.Layer;
    map.addLayer(layer);
    return () => {
      map.removeLayer(layer);
    };
  }, [map, spots]);

  return null;
}
