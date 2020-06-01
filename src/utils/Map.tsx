import {
    GoogleMap,
    Marker,
    withGoogleMap,
    WithGoogleMapProps,
    withScriptjs,
    WithScriptjsProps,
    DirectionsRenderer, InfoWindow
} from "react-google-maps";
import React, {FC, useEffect, useState} from "react";
import TextField from "@material-ui/core/TextField";
import {Form} from "react-bootstrap";
import {Point} from "../http/httpTypes";
import {connect} from "react-redux";
import {idiomToProps, StateProps} from "../store/appStore";
import {Button} from "@material-ui/core";

interface IProps extends WithScriptjsProps, WithGoogleMapProps {
    markers: Point[]
    onClick: any
    markerHandler: any
    callback: any

}

const Map : FC<IProps> = (props) => {
    const TITLE = "TITLE_GROUP"
    const DESCRIPTION = "DESCRIPTION_GROUP"

    const [edit,setEdit] = useState<boolean>(true)
    const [open,setOpen] = useState<any>({i:null, open:false})
    const [directions,setDirections] = useState<any>()
    const [points, setPoints] = useState<Point[]>([])
    const directionsService = new google.maps.DirectionsService();
    const [ways,setWays] = useState<google.maps.DirectionsWaypoint[]>([]);
    useEffect(()=>{

        directionsService.route(
            {
                origin: points.length < 2 ? undefined : points[0].point,
                destination: points.length < 2 ? undefined : points[points.length-1].point,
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
            intPoints.push({location:points[i].point, stopover:true})
        };
        setWays(intPoints);
    },[points])

    useEffect(() => {
        setPoints(props.markers)
    }, [props.markers])


    const clicked=(index:number)=>{
            setOpen({i:index, open:true})
        console.log("click")
    }

    const addInfo=()=>{
        setEdit(!edit)
        console.log(edit)
    }

    const handleDesc = (event: any, i:number) => {
        const input = event.currentTarget
        const value = input.value
        const id = input.id
        let titleInput = points[i].title
        let textInput = points[i].text
        let pt = points[i].point

        switch (id) {
            case TITLE:
                titleInput = value as string
                break;
            case DESCRIPTION:
                textInput = value as string
                break;
        }

        let p = [...points]
        p[i].text = textInput
        p[i].title = titleInput
        p[i].point = pt

        setPoints(p)
    }

    useEffect(() =>{
            props.callback(points)
    },[points]
    )


    return (
        <GoogleMap onClick={props.onClick}
            defaultZoom={8} defaultCenter={{lat: 38.736946, lng: -9.142685}}
            defaultOptions={{mapTypeId: google.maps.MapTypeId.TERRAIN}}>
            {points.map((p:Point, index) => (

                    <Marker label={{text: `${index}`, color: 'white'}}
                            onRightClick={() => props.markerHandler(index)} position={p.point}
                            onClick={() => clicked(index)} >
                        {open.open && open.i === index ?
                        <InfoWindow onCloseClick={() => setOpen({i:index, open:false})}>
                            <div>
                                <Form.Group controlId={TITLE}>
                                    <Form.Control style={{fontSize:"small"}} disabled={edit} placeholder={p.title !== ""? p.title
                                    :
                                    "Local"}
                                     onChange={(event: any) => handleDesc(event, index)}/>
                                </Form.Group>
                                <Form.Group controlId={DESCRIPTION}>
                                    <Form.Control disabled={edit} as="textarea" maxLength={500} style={{fontSize:"small",resize: 'none'}}
                                                  placeholder={p.text !== "" ? p.text
                                                      :
                                                      'Escreva algo sobre este local'}
                                                  onChange={(event: any) => handleDesc(event, index)}
                                                  />
                                </Form.Group>
                                <Button style={{"fontSize": "smaller", "backgroundColor": "#3e8e41"}} onClick={addInfo}>Editar</Button><p/>

                                <span  style={{"fontSize": "smaller", "color":"grey"}}>lat: {p.point.lat} <br/> lon: {p.point.lng}</span>
                            </div>
                        </InfoWindow>
                            :null}
                    </Marker>
            ))}
            <DirectionsRenderer
                defaultOptions={{suppressMarkers:true}}
                directions={directions}
            />
        </GoogleMap>
    )
}

export default connect(idiomToProps)(withScriptjs(withGoogleMap(Map)))
