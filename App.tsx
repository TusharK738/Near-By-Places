/**
 * Sample React Native App
 * https://github.com/facebook/react-native
 *
 * @format
 */

import React, {useEffect, useState} from 'react';
import {StyleSheet, View, Text, ActivityIndicator, TouchableOpacity} from 'react-native';
import MapView, {Marker} from 'react-native-maps';
import {NativeModules, Platform} from 'react-native';

const {LocationModule} = NativeModules;

type Place = {
  name: string;
  latitude: number;
  longitude: number;
  distance: number;
  isMock?: boolean;
};

export default function App() {
  const [places, setPlaces] = useState<Place[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let mounted = true;
    async function fetchPlaces() {
      if (!LocationModule || !LocationModule.getNearbyPlaces) {
        setError('Location native module not available');
        setLoading(false);
        return;
      }

      try {
        // Let native module handle permission requests; it will reject with `permission_denied` if unavailable.
        const data = await LocationModule.getNearbyPlaces();
        if (!mounted) return;
        setPlaces(Array.isArray(data) ? data : []);
      } catch (e: any) {
        setError(String(e));
      } finally {
        if (mounted) setLoading(false);
      }
    }

    fetchPlaces();

    return () => {
      mounted = false;
    };
  }, []);

  if (loading) {
    return (
      <View style={styles.center}>
        <ActivityIndicator size="large" />
      </View>
    );
  }

  if (error) {
    return (
      <View style={styles.center}>
        <Text>{error}</Text>
      </View>
    );
  }

  const initialRegion = {
    latitude: 28.6139,
    longitude: 77.2090,
    latitudeDelta: 0.05,
    longitudeDelta: 0.05,
  };

  const usingMock = places.some(p => p.isMock === true);

  async function retryFetch() {
    setLoading(true);
    setError(null);
    try {
      const data = await LocationModule.getNearbyPlaces();
      setPlaces(Array.isArray(data) ? data : []);
    } catch (e: any) {
      setError(String(e));
    } finally {
      setLoading(false);
    }
  }

  return (
    <View style={styles.container}>
      {usingMock && (
        <View style={styles.mockBannerContainer} pointerEvents="box-none">
          <View style={styles.mockBanner}>
            <Text style={styles.mockText}>Showing mock data (location unavailable or failed)</Text>
            <TouchableOpacity onPress={retryFetch} style={styles.retryButton}>
              <Text style={styles.retryText}>Retry</Text>
            </TouchableOpacity>
          </View>
        </View>
      )}
      <MapView style={styles.container} initialRegion={initialRegion}>
        {places.map((p, i) => (
          <Marker
            key={i}
            coordinate={{latitude: p.latitude, longitude: p.longitude}}
            title={p.name}
            description={`Distance: ${p.distance} km`}
          />
        ))}
      </MapView>
    </View>
  );
}

const styles = StyleSheet.create({
  container: {flex: 1},
  center: {flex: 1, alignItems: 'center', justifyContent: 'center'},
  mockBannerContainer: {
    position: 'absolute',
    top: 12,
    left: 12,
    right: 12,
    zIndex: 10,
    alignItems: 'center',
  },
  mockBanner: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: 'rgba(255,255,0,0.95)',
    paddingHorizontal: 10,
    paddingVertical: 6,
    borderRadius: 6,
  },
  mockText: {flex: 1, textAlign: 'left'},
  retryButton: {marginLeft: 8, paddingHorizontal: 8, paddingVertical: 4, backgroundColor: '#222', borderRadius: 4},
  retryText: {color: '#fff'},
});
