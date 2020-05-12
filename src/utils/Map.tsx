import {GoogleMap, Marker, withGoogleMap, WithGoogleMapProps, withScriptjs, WithScriptjsProps,DirectionsRenderer} from "react-google-maps";
import React, {FC, useEffect, useState} from "react";
import {LatLng} from './../http/httpTypes'



interface IProps extends WithScriptjsProps, WithGoogleMapProps {
    markers: LatLng[]
    onClick: any
    markerHandler: any

}


const Map : FC<IProps> = (props) => {

    const [directions,setDirections] = useState<any>()
    const [points, setPoints] = useState<LatLng[]>([])
    const [hidden,setHidden] = useState<boolean>(true)
    const directionsService = new google.maps.DirectionsService();
    useEffect(()=>{

        directionsService.route(
            {

                origin: points[0],
                destination: points[1],
                travelMode: google.maps.TravelMode.DRIVING
            },
            (result, status) => {
                if (status === google.maps.DirectionsStatus.OK) {
                    setDirections(result);
                } else {
                    console.error(`error fetching directions ${result}`);
                }
            }
        );

    },[points])

   
    useEffect(() => {
        setPoints(props.markers)
    }, [props.markers])

    return (
        <GoogleMap onClick={props.onClick}
            defaultZoom={8} defaultCenter={{lat: 38.736946, lng: -9.142685}}>
            {points.map((p, index) => (
                <Marker onRightClick={() => props.markerHandler(index)} position={{lat: p.lat, lng: p.lng}}/>
            ))}
            <DirectionsRenderer
                defaultOptions={{suppressMarkers:true}}

                directions={directions}
            />
        </GoogleMap>
    )
}

export default withScriptjs(withGoogleMap(Map))