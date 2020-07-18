import React, {FC, useEffect, useState} from 'react';
import {connect} from "react-redux";
import {feedbackToProps, IdiomFeedbackProps, idiomToProps, StateProps, stateToProps} from "../../../store/appStore";
import {AllUsersOrder, GeoPoint} from "../../../http/httpTypes";
import {deleteGeopoint, getGeopoint, getGeopoints} from "../../../http/http";
import {Button, Card, CardActionArea, CardActions, CardContent, CardMedia} from "@material-ui/core";
import Logotipo from "../../../assets/Logotipo.svg"
import "./ListGeoPoints.css"
import GeneralServices from './../../../services/GeneralServices.json'
import {RouteComponentProps} from "react-router";
import {MdDelete} from "react-icons/md";

interface IProps extends IdiomFeedbackProps, StateProps, RouteComponentProps<any> {
    by:string
    value: string
    order:string
    page: number
}

const ListGeoPoints : FC<IProps> = (props) => {

    const [points, setPoints] = useState<GeoPoint[]>([])
    const [elements, setElements] = useState<number>(5)
    const [value, setValue] = useState<AllUsersOrder>( {by:props.by, value: props.value, order: ''})
    const [total, setTotal] = useState<number>(0)

    useEffect(()=>{
        if(props.token !== '')
        getGeopoints(props.token, props.page, elements,value, props.idiom.idiom).then(
            response=>{
                console.log(response.data)
                setPoints(response.data.content)
                setTotal(response.data.total)
            }
        )
    },[props.token, props.page, props.order, props.by, props.value])


    const goto=(id:number)=>{
        props.history.push(GeneralServices.paths.geopoint + '/' + id)
    }

  return (
    <div className='geopoints-list-wrapper'>

            {points.map((p:GeoPoint, i:number)=>(
                <Card className='geopoint-card-wrapper'>
                <CardActionArea>
                    <CardMedia
                        component="img"
                        alt="geopoint photo"
                        height="140"
                        image= {p.photos.length !==0 ? p.photos[0]: Logotipo}
                        title={p.title}
                    />
                    <CardContent>
                        <span>{p.title}</span>
                    </CardContent>
                </CardActionArea>
                <CardActions>
                <Button size="small" color="primary" onClick={()=>goto(p.id)}>
                Ver GeoPonto
                </Button>
                </CardActions>
                </Card>
                ))}


    </div>
  );
}

export default connect(stateToProps, feedbackToProps)(ListGeoPoints);
