import {GoogleMap, Marker, withGoogleMap, WithGoogleMapProps, withScriptjs, WithScriptjsProps,DirectionsRenderer} from "react-google-maps";
import React, {FC, useEffect, useState} from "react";


interface IProps extends WithScriptjsProps, WithGoogleMapProps {
    markers: google.maps.LatLng[]
    onClick: any
    markerHandler: any

}

const Map : FC<IProps> = (props) => {

    const [directions,setDirections] = useState<any>()
    const [points, setPoints] = useState<google.maps.LatLng[]>([])
    const directionsService = new google.maps.DirectionsService();
    const [ways,setWays] = useState<google.maps.DirectionsWaypoint[]>([]);
    useEffect(()=>{

        directionsService.route(
            {
                origin: points[0],
                destination: points.length < 2 ? undefined : points[points.length-1],
                travelMode: google.maps.TravelMode.WALKING,
                waypoints: ways

            },
            (result, status) => {
                if (status === google.maps.DirectionsStatus.OK) {
                    setDirections(result);
                } else {
                    console.error(`error fetching directions ${result}`);
                }
            }
        );

    },[ways])

    useEffect(()=>{
        let intPoints : google.maps.DirectionsWaypoint[] = [];
        for( let i=1; i< points.length;i++){
            intPoints.push({location:points[i], stopover:true})
        };
        setWays(intPoints);
    },[points])

    useEffect(() => {
        setPoints(props.markers)
    }, [props.markers])

    return (
        <GoogleMap onClick={props.onClick}
            defaultZoom={8} defaultCenter={{lat: 38.736946, lng: -9.142685}}
            defaultOptions={{mapTypeId: google.maps.MapTypeId.TERRAIN}}>
            {points.map((p:google.maps.LatLng, index) => (
                <Marker label={{text: `${index}`, color: 'white'}}
                        onRightClick={() => props.markerHandler(index)} position={p}/>
            ))}
            <DirectionsRenderer
                defaultOptions={{suppressMarkers:true}}
                directions={directions}
            />
        </GoogleMap>
    )
}

export default withScriptjs(withGoogleMap(Map))
